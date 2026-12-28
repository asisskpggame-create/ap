package com.lifeos.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.lifeos.core.data.entity.ReminderEntity

/** Reminders table access (all `suspend`, ADR-005). Scheduling itself is P4-3. */
@Dao
interface ReminderDao {
    @Insert
    suspend fun insert(reminder: ReminderEntity)

    @Update
    suspend fun update(reminder: ReminderEntity)

    @Query("SELECT * FROM reminders ORDER BY triggerAtEpochMillis, id")
    suspend fun getAll(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: String): ReminderEntity?

    /** Enabled and not completed, soonest first (what the scheduler needs). */
    @Query(
        "SELECT * FROM reminders WHERE isEnabled = 1 AND completedAtEpochMillis IS NULL " +
            "ORDER BY triggerAtEpochMillis, id",
    )
    suspend fun getActive(): List<ReminderEntity>

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun delete(id: String)
}
