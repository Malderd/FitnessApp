package com.example.fitnessapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.fitnessapp.data.dao.*
import com.example.fitnessapp.data.entity.*

@Database(
    entities = [
        UserEntity::class,
        TrainingSessionEntity::class,
        BookingEntity::class,
        SubscriptionPlanEntity::class,
        SubscriptionFeatureEntity::class,
        UserSubscriptionEntity::class,
        NotificationEntity::class,
        ChatMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FitnessDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun trainingSessionDao(): TrainingSessionDao
    abstract fun bookingDao(): BookingDao
    abstract fun subscriptionPlanDao(): SubscriptionPlanDao
    abstract fun subscriptionFeatureDao(): SubscriptionFeatureDao
    abstract fun userSubscriptionDao(): UserSubscriptionDao
    abstract fun notificationDao(): NotificationDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {

        @Volatile
        private var INSTANCE: FitnessDatabase? = null

        fun getDatabase(context: Context): FitnessDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitnessDatabase::class.java,
                    "fitness_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}