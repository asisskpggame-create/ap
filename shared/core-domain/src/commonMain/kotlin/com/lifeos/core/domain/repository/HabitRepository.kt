package com.lifeos.core.domain.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId

interface HabitRepository {
    suspend fun getAll(): AppResult<List<Habit>>
    suspend fun upsert(habit: Habit): AppResult<Unit>
    suspend fun getCheckIns(habitId: HabitId): AppResult<List<HabitCheckIn>>
    suspend fun getAllCheckIns(): AppResult<List<HabitCheckIn>>

    /** Checking in twice on the same day is a no-op. */
    suspend fun addCheckIn(checkIn: HabitCheckIn): AppResult<Unit>
    suspend fun removeCheckIn(checkIn: HabitCheckIn): AppResult<Unit>
}
