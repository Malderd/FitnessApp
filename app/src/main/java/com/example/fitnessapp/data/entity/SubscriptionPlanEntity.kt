package com.example.fitnessapp.data.entity

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "subscription_plans")
data class SubscriptionPlanEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val price: Double,
    val durationDays: Int,
    val visitsLimit: Int? = null,
    val description: String
) {
    @Ignore
    var features: List<String> = emptyList()
}