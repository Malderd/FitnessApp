package com.example.fitnessapp.data.dao

import androidx.room.*
import com.example.fitnessapp.data.entity.TrainingSessionEntity

@Dao
interface TrainingSessionDao {

    @Query("SELECT * FROM training_sessions")
    suspend fun getAll(): List<TrainingSessionEntity>

    @Query("SELECT * FROM training_sessions WHERE id = :id")
    suspend fun getById(id: Long): TrainingSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: TrainingSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<TrainingSessionEntity>)

    @Query("DELETE FROM training_sessions")
    suspend fun deleteAll()

    @Query("DELETE FROM training_sessions WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)
}