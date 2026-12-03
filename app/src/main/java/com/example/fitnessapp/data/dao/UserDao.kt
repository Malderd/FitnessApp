package com.example.fitnessapp.data.dao

import androidx.room.*
import com.example.fitnessapp.data.entity.UserEntity

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun deleteAll()

    @Query("SELECT * FROM users WHERE firebaseUid = :uid")
    suspend fun getByFirebaseUid(uid: String): UserEntity?
}