package com.example.fitnessapp.data.dao

import androidx.room.*
import com.example.fitnessapp.data.entity.UserSubscriptionEntity

@Dao
interface UserSubscriptionDao {

    @Query("SELECT * FROM user_subscriptions WHERE userId = :userId")
    suspend fun getByUserId(userId: Long): List<UserSubscriptionEntity>

    @Query("""
        SELECT * FROM user_subscriptions
        WHERE userId = :userId AND status = 'ACTIVE'
    """)
    suspend fun getActiveSubscriptions(
        userId: Long
    ): List<UserSubscriptionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subscription: UserSubscriptionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(subscriptions: List<UserSubscriptionEntity>)

    @Query("DELETE FROM user_subscriptions")
    suspend fun deleteAll()
}