package com.example.fitnessapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "training_sessions")
data class TrainingSessionEntity(
    @PrimaryKey
    val id: Long,
    val trainingId: Long,
    val name: String,
    val description: String,
    val imageKey: String,
    val trainerName: String,
    val roomName: String,
    val startAt: String,
    val endAt: String,
    val maxParticipants: Int,
    val availablePlaces: Int,
    val status: String
)