package com.example.fitnessapp.data.dao

import androidx.room.*
import com.example.fitnessapp.data.entity.ChatMessageEntity

@Dao
interface ChatMessageDao {

    @Query("""
        SELECT * FROM chat_messages
        WHERE userId = :userId
        ORDER BY id ASC
    """)
    suspend fun getByUserId(userId: Long): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<ChatMessageEntity>)

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAll()
}