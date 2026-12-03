package com.example.fitnessapp.data.dao

import androidx.room.*
import com.example.fitnessapp.data.entity.BookingEntity

@Dao
interface BookingDao {

    @Query("SELECT * FROM bookings WHERE userId = :userId")
    suspend fun getByUserId(userId: Long): List<BookingEntity>

    @Query("""
        SELECT * FROM bookings
        WHERE userId = :userId AND status = 'BOOKED'
    """)
    suspend fun getActiveBookings(userId: Long): List<BookingEntity>

    @Query("""
        SELECT * FROM bookings
        WHERE userId = :userId AND status = 'ATTENDED'
    """)
    suspend fun getVisits(userId: Long): List<BookingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(booking: BookingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bookings: List<BookingEntity>)

    @Query("DELETE FROM bookings")
    suspend fun deleteAll()
}