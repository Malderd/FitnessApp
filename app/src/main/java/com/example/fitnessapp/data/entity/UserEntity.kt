package com.example.fitnessapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val createdAt: String,
    val updatedAt: String,
    val firebaseUid: String = ""
)