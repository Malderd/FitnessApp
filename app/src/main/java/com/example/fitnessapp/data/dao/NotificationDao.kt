package com.example.fitnessapp.data.dao

import androidx.room.*
import com.example.fitnessapp.data.entity.NotificationEntity

@Dao
interface NotificationDao {

    @Query("""
        SELECT * FROM notifications
        WHERE userId = :userId
        ORDER BY id DESC
    """)
    suspend fun getByUserId(userId: Long): List<NotificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<NotificationEntity>)

    @Query("DELETE FROM notifications")
    suspend fun deleteAll()
}