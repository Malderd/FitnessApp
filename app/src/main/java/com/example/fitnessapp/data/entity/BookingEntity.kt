package com.example.fitnessapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey
    val id: Long,
    val userId: Long,
    val sessionId: Long,
    val userSubscriptionId: Long,
    val trainingName: String,
    val imageKey: String,
    val trainerName: String,
    val roomName: String,
    val startAt: String,
    val endAt: String,
    val bookedAt: String,
    val cancelledAt: String?,
    val visitedAt: String?,
    val status: String
)