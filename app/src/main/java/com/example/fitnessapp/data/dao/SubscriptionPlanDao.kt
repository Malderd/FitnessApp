package com.example.fitnessapp.data.dao

import androidx.room.*
import com.example.fitnessapp.data.entity.SubscriptionPlanEntity

@Dao
interface SubscriptionPlanDao {

    @Query("SELECT * FROM subscription_plans")
    suspend fun getAll(): List<SubscriptionPlanEntity>

    @Query("SELECT * FROM subscription_plans WHERE id = :id")
    suspend fun getById(id: Long): SubscriptionPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(plans: List<SubscriptionPlanEntity>)

    @Query("DELETE FROM subscription_plans")
    suspend fun deleteAll()
}