package com.lifeos.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.lifeos.core.data.entity.HabitCheckInEntity
import com.lifeos.core.data.entity.HabitEntity

/**
 * Habits and their check-ins (all `suspend`, ADR-005). [insertCheckIn] on an existing (habitId, date) fails because of
 * the composite primary key; the repository decides how to treat a repeated tick. Streaks are derived, never stored.
 */
@Dao
interface HabitDao {
    @Insert
    suspend fun insert(habit: HabitEntity)

    @Update
    suspend fun update(habit: HabitEntity)

    @Query("SELECT * FROM habits ORDER BY title")
    suspend fun getAll(): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getById(id: String): HabitEntity?

    @Query("UPDATE habits SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: String)

    @Insert
    suspend fun insertCheckIn(checkIn: HabitCheckInEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM habit_check_ins WHERE habitId = :habitId AND date = :date)")
    suspend fun checked(habitId: String, date: String): Boolean

    @Query("DELETE FROM habit_check_ins WHERE habitId = :habitId AND date = :date")
    suspend fun deleteCheckIn(habitId: String, date: String)

    @Query("SELECT * FROM habit_check_ins WHERE habitId = :habitId ORDER BY date")
    suspend fun getCheckInsOf(habitId: String): List<HabitCheckInEntity>

    @Query("SELECT * FROM habit_check_ins ORDER BY habitId, date")
    suspend fun getAllCheckIns(): List<HabitCheckInEntity>
}
