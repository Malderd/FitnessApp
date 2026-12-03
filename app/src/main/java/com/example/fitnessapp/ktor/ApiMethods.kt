package com.example.fitnessapp.ktor

import androidx.room.withTransaction
import com.example.fitnessapp.data.FitnessDatabase
import com.example.fitnessapp.data.entity.*
import com.example.fitnessapp.data.remote.NetworkClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.*
import java.io.IOException

private const val base_url = "http://172.20.10.2:8080/api"

private val json = Json {
    ignoreUnknownKeys = true
}


// Синхронизация пользователя после регистрации
suspend fun syncUser(
    token: String,
    name: String,
    firebaseUid: String,
    database: FitnessDatabase
): UserEntity {

    val response: HttpResponse =
        NetworkClient.client.post("$base_url/users/sync") {
            headers {
                append("Authorization", "Bearer $token")
            }
            url {
                parameters.append("name", name)
            }
        }

    if (response.status.isSuccess()) {

        val user = response.body<UserEntity>()
            .copy(firebaseUid = firebaseUid)
        try {

            database.userDao().insert(user)

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            throw e
        }

        return user

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Получение данных текущего пользователя
suspend fun getCurrentUser(
    token: String,
    userId: Long?,
    database: FitnessDatabase,
    onCached: () -> Unit = {},
    firebaseUid: String
): UserEntity {

    val response = getResponseOrNull {
        NetworkClient.client.get("$base_url/users/me") {
            headers {
                append("Authorization", "Bearer $token")
            }
        }
    }

    if (response == null) {

        val user = userId?.let {
            database.userDao().getById(it)
        } ?: throw Exception("Нет сохранённых данных пользователя")

        onCached()
        return user
    }

    if (response.status.isSuccess()) {

        val user = response.body<UserEntity>()
            .copy(firebaseUid = firebaseUid)
        database.userDao().insert(user)
        return user

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Обновление личных данных
suspend fun updateUser(
    token: String,
    name: String,
    phone: String,
    database: FitnessDatabase,
    firebaseUid: String
): UserEntity {

    val response: HttpResponse =
        NetworkClient.client.put("$base_url/users/me") {
            headers {
                append("Authorization", "Bearer $token")
            }
            url {
                parameters.append("name", name)
                parameters.append("phone", phone)
            }
        }

    if (response.status.isSuccess()) {

        val user = response.body<UserEntity>()
            .copy(firebaseUid = firebaseUid)
        database.userDao().insert(user)
        return user

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Получение расписания на выбранную дату
suspend fun getSchedule(
    date: String,
    database: FitnessDatabase,
    onCached: () -> Unit = {}
): List<TrainingSessionEntity> {

    val response = getResponseOrNull {
        NetworkClient.client.get("$base_url/schedule") {
            url {
                parameters.append("date", date)
            }
        }
    }

    if (response == null) {

        val sessions = database.trainingSessionDao().getAll()
        val result = mutableListOf<TrainingSessionEntity>()

        for (session in sessions) {
            if (getSessionDate(session) == date &&
                session.status == "SCHEDULED"
            ) {
                result.add(session)
            }
        }

        onCached()

        return result.sortedBy { it.startAt }
    }

    if (response.status.isSuccess()) {

        val sessions = response.body<List<TrainingSessionEntity>>()

        database.withTransaction {

            val oldSessions = database.trainingSessionDao().getAll()
            val ids = mutableListOf<Long>()

            for (session in oldSessions) {
                if (getSessionDate(session) == date) {
                    ids.add(session.id)
                }
            }

            if (ids.isNotEmpty()) {
                database.trainingSessionDao().deleteByIds(ids)
            }

            database.trainingSessionDao().insertAll(sessions)
        }

        return sessions

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Получение информации о конкретной тренировке
suspend fun getTrainingSession(
    id: Long,
    database: FitnessDatabase,
    onCached: () -> Unit = {}
): TrainingSessionEntity {

    val response = getResponseOrNull {
        NetworkClient.client.get("$base_url/schedule/$id")
    }

    if (response == null) {

        val session = database.trainingSessionDao().getById(id)
            ?: throw Exception("Нет сохранённой тренировки")

        onCached()

        return session
    }

    if (response.status.isSuccess()) {

        val session = response.body<TrainingSessionEntity>()

        database.trainingSessionDao().insert(session)

        return session

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Получение записей пользователя
suspend fun getBookings(
    token: String,
    userId: Long,
    database: FitnessDatabase,
    onCached: () -> Unit = {}
): List<BookingEntity> {

    val response = getResponseOrNull {
        NetworkClient.client.get("$base_url/bookings") {
            headers {
                append("Authorization", "Bearer $token")
            }
        }
    }

    if (response == null) {

        onCached()

        return database.bookingDao().getByUserId(userId)
    }

    if (response.status.isSuccess()) {

        val bookings = response.body<List<BookingEntity>>()
        val result = mutableListOf<BookingEntity>()

        for (booking in bookings) {
            result.add(
                booking.copy(userId = userId)
            )
        }

        database.withTransaction {
            database.bookingDao().deleteAll()
            database.bookingDao().insertAll(result)
        }

        return result

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Запись на тренировку
suspend fun createBooking(
    token: String,
    userId: Long,
    sessionId: Long,
    database: FitnessDatabase
): BookingEntity {

    val response: HttpResponse =
        NetworkClient.client.post("$base_url/bookings") {
            headers {
                append("Authorization", "Bearer $token")
            }
            url {
                parameters.append("sessionId", sessionId.toString())
            }
        }

    if (response.status.isSuccess()) {

        val booking = response.body<BookingEntity>()
            .copy(userId = userId)

        database.bookingDao().insert(booking)

        return booking

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Отмена записи на тренировку
suspend fun cancelBooking(
    token: String,
    userId: Long,
    bookingId: Long,
    database: FitnessDatabase
): BookingEntity {

    val response: HttpResponse =
        NetworkClient.client.patch(
            "$base_url/bookings/$bookingId/cancel"
        ) {
            headers {
                append("Authorization", "Bearer $token")
            }
        }

    if (response.status.isSuccess()) {

        val booking = response.body<BookingEntity>()
            .copy(userId = userId)

        database.bookingDao().insert(booking)

        return booking

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Получение всех доступных тарифов
suspend fun getSubscriptionPlans(
    database: FitnessDatabase,
    onCached: () -> Unit = {}
): List<SubscriptionPlanEntity> {

    val response = getResponseOrNull {
        NetworkClient.client.get("$base_url/subscription-plans")
    }

    if (response == null) {

        val plans = database.withTransaction {

            val localPlans = database.subscriptionPlanDao().getAll()

            for (plan in localPlans) {
                plan.features = database.subscriptionFeatureDao()
                    .getByPlanId(plan.id)
                    .map { it.featureText }
            }

            localPlans
        }

        onCached()

        return plans
    }

    if (response.status.isSuccess()) {

        val plans = response.body<List<SubscriptionPlanEntity>>()

        val features = mutableListOf<SubscriptionFeatureEntity>()

        for (plan in plans) {

            for ((index, feature) in plan.features.withIndex()) {

                features.add(
                    SubscriptionFeatureEntity(
                        planId = plan.id,
                        featureText = feature,
                        sortOrder = index
                    )
                )
            }
        }

        database.withTransaction {

            database.subscriptionFeatureDao().deleteAll()
            database.subscriptionPlanDao().deleteAll()

            database.subscriptionPlanDao().insertAll(plans)
            database.subscriptionFeatureDao().insertAll(features)
        }

        return plans

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Получение информации о конкретном тарифе
suspend fun getSubscriptionPlan(
    id: Long,
    database: FitnessDatabase,
    onCached: () -> Unit = {}
): SubscriptionPlanEntity {

    val response = getResponseOrNull {
        NetworkClient.client.get("$base_url/subscription-plans/$id")
    }

    if (response == null) {

        val plan = database.withTransaction {

            val localPlan = database.subscriptionPlanDao().getById(id)
                ?: throw Exception("Нет сохранённого тарифа")

            localPlan.features = database.subscriptionFeatureDao()
                .getByPlanId(id)
                .map { it.featureText }

            localPlan
        }

        onCached()

        return plan
    }

    if (response.status.isSuccess()) {

        val plan = response.body<SubscriptionPlanEntity>()

        val features = mutableListOf<SubscriptionFeatureEntity>()

        for ((index, feature) in plan.features.withIndex()) {

            features.add(
                SubscriptionFeatureEntity(
                    planId = plan.id,
                    featureText = feature,
                    sortOrder = index
                )
            )
        }

        database.withTransaction {

            database.subscriptionPlanDao().insertAll(listOf(plan))

            database.subscriptionFeatureDao().deleteByPlanId(id)
            database.subscriptionFeatureDao().insertAll(features)
        }

        return plan

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Получение абонементов пользователя
suspend fun getUserSubscriptions(
    token: String,
    userId: Long,
    database: FitnessDatabase,
    onCached: () -> Unit = {}
): List<UserSubscriptionEntity> {

    val response = getResponseOrNull {
        NetworkClient.client.get("$base_url/subscriptions") {
            headers {
                append("Authorization", "Bearer $token")
            }
        }
    }

    if (response == null) {

        onCached()

        return database.userSubscriptionDao().getByUserId(userId)
    }

    if (response.status.isSuccess()) {

        val subscriptions =
            response.body<List<UserSubscriptionEntity>>()

        val result = mutableListOf<UserSubscriptionEntity>()

        for (subscription in subscriptions) {

            result.add(
                subscription.copy(userId = userId)
            )
        }

        database.withTransaction {

            database.userSubscriptionDao().deleteAll()
            database.userSubscriptionDao().insertAll(result)
        }

        return result

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Покупка абонемента
suspend fun purchaseSubscription(
    token: String,
    userId: Long,
    planId: Long,
    database: FitnessDatabase
): UserSubscriptionEntity {

    val response: HttpResponse =
        NetworkClient.client.post("$base_url/subscriptions/purchase") {
            headers {
                append("Authorization", "Bearer $token")
            }
            url {
                parameters.append("planId", planId.toString())
            }
        }

    if (response.status.isSuccess()) {

        val subscription = response.body<UserSubscriptionEntity>()
            .copy(userId = userId)

        database.userSubscriptionDao().insert(subscription)

        return subscription

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Получение истории посещений
suspend fun getVisits(
    token: String,
    userId: Long,
    database: FitnessDatabase,
    onCached: () -> Unit = {}
): List<BookingEntity> {

    getBookings(token, userId, database, onCached)

    return database.bookingDao().getVisits(userId)
}


// Получение уведомлений пользователя
suspend fun getNotifications(
    token: String,
    userId: Long,
    database: FitnessDatabase,
    onCached: () -> Unit = {}
): List<NotificationEntity> {

    val response = getResponseOrNull {
        NetworkClient.client.get("$base_url/notifications") {
            headers {
                append("Authorization", "Bearer $token")
            }
        }
    }

    if (response == null) {

        onCached()

        return database.notificationDao().getByUserId(userId)
    }

    if (response.status.isSuccess()) {

        val notifications =
            response.body<List<NotificationEntity>>()

        val result = mutableListOf<NotificationEntity>()

        for (notification in notifications) {

            result.add(
                notification.copy(userId = userId)
            )
        }

        database.withTransaction {

            database.notificationDao().deleteAll()
            database.notificationDao().insertAll(result)
        }

        return result

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Отметка уведомления как прочитанного
suspend fun markAsRead(
    token: String,
    userId: Long,
    notificationId: Long,
    database: FitnessDatabase
): NotificationEntity {

    val response: HttpResponse =
        NetworkClient.client.patch(
            "$base_url/notifications/$notificationId/read"
        ) {
            headers {
                append("Authorization", "Bearer $token")
            }
        }

    if (response.status.isSuccess()) {

        val notification = response.body<NotificationEntity>()
            .copy(userId = userId)

        database.notificationDao().insert(notification)

        return notification

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Получение истории сообщений
suspend fun getMessages(
    token: String,
    userId: Long,
    database: FitnessDatabase,
    onCached: () -> Unit = {}
): List<ChatMessageEntity> {

    val response = getResponseOrNull {
        NetworkClient.client.get("$base_url/chat/messages") {
            headers {
                append("Authorization", "Bearer $token")
            }
        }
    }

    if (response == null) {

        onCached()

        return database.chatMessageDao().getByUserId(userId)
    }

    if (response.status.isSuccess()) {

        val messages = response.body<List<ChatMessageEntity>>()

        val result = mutableListOf<ChatMessageEntity>()

        for (message in messages) {

            result.add(
                message.copy(userId = userId)
            )
        }

        database.withTransaction {

            database.chatMessageDao().deleteAll()
            database.chatMessageDao().insertAll(result)
        }

        return result

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Отправка сообщения ИИ-помощнику
suspend fun sendMessage(
    token: String,
    userId: Long,
    content: String,
    database: FitnessDatabase
): List<ChatMessageEntity> {

    val response: HttpResponse =
        NetworkClient.client.post("$base_url/chat/messages") {
            headers {
                append("Authorization", "Bearer $token")
            }
            url {
                parameters.append("content", content)
            }
        }

    if (response.status.isSuccess()) {

        val result = response.body<JsonObject>()

        val userMessage =
            json.decodeFromJsonElement<ChatMessageEntity>(
                result.getValue("userMessage")
            ).copy(userId = userId)

        val assistantMessage =
            json.decodeFromJsonElement<ChatMessageEntity>(
                result.getValue("assistantMessage")
            ).copy(userId = userId)

        val messages = listOf(
            userMessage,
            assistantMessage
        )

        database.chatMessageDao().insertAll(messages)

        return messages

    } else {
        throw Exception("Ошибка: Статус ответа ${response.status.value}")
    }
}


// Очистка персональных данных из Room
suspend fun clearUserData(
    database: FitnessDatabase
) {

    database.withTransaction {

        database.chatMessageDao().deleteAll()
        database.notificationDao().deleteAll()
        database.bookingDao().deleteAll()
        database.userSubscriptionDao().deleteAll()
        database.userDao().deleteAll()
    }
}


// Выполнение GET-запроса с обработкой сетевых ошибок
private suspend fun getResponseOrNull(
    request: suspend () -> HttpResponse
): HttpResponse? {

    try {
        return request()

    } catch (e: CancellationException) {
        throw e

    } catch (e: HttpRequestTimeoutException) {
        return null

    } catch (e: IOException) {
        return null
    }
}


// Определение даты тренировки по московскому времени
private fun getSessionDate(
    session: TrainingSessionEntity
): String {

    return java.time.OffsetDateTime.parse(session.startAt)
        .atZoneSameInstant(java.time.ZoneId.of("Europe/Moscow"))
        .toLocalDate()
        .toString()
}