package com.example.fitnessapp.data.dao

import androidx.room.*
import com.example.fitnessapp.data.entity.SubscriptionFeatureEntity

@Dao
interface SubscriptionFeatureDao {

    @Query("""
        SELECT * FROM subscription_features
        WHERE planId = :planId
        ORDER BY sortOrder ASC
    """)
    suspend fun getByPlanId(planId: Long): List<SubscriptionFeatureEntity>

    @Insert
    suspend fun insertAll(features: List<SubscriptionFeatureEntity>)

    @Query("DELETE FROM subscription_features WHERE planId = :planId")
    suspend fun deleteByPlanId(planId: Long)

    @Query("DELETE FROM subscription_features")
    suspend fun deleteAll()
}