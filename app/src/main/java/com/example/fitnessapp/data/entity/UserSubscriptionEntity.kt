package com.example.fitnessapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "user_subscriptions")
data class UserSubscriptionEntity(
    @PrimaryKey val id: Long,
    val userId: Long = 0L,
    val planId: Long,
    val planName: String,
    val purchasePrice: Double,
    val purchasedAt: String,
    val startAt: String,
    val expiresAt: String,
    val visitsLimit: Int? = null,
    val visitsRemaining: Int? = null,
    val status: String
)