package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.dao.HabitDao
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId
import com.lifeos.core.domain.repository.HabitRepository

class HabitRepositoryImpl(
    private val dao: HabitDao,
    private val transactions: TransactionRunner,
) : HabitRepository {
    override suspend fun getAll(): AppResult<List<Habit>> = storageCall { dao.getAll().map { it.toDomain() } }

    override suspend fun getAllCheckIns(): AppResult<List<HabitCheckIn>> =
        storageCall { dao.getAllCheckIns().map { it.toDomain() } }

    override suspend fun upsert(habit: Habit): AppResult<Unit> = storageCall {
        val entity = habit.toEntity()
        if (dao.getById(entity.id) == null) dao.insert(entity) else dao.update(entity)
    }

    /** A habit without check-ins (or an unknown habit) gives an empty list. Oldest day first. */
    override suspend fun getCheckIns(habitId: HabitId): AppResult<List<HabitCheckIn>> =
        storageCall { dao.getCheckInsOf(habitId.value).map { it.toDomain() } }

    /** Same habit + same day again = already recorded (no-op success). Unknown habit = NotFound. */
    override suspend fun addCheckIn(checkIn: HabitCheckIn): AppResult<Unit> {
        val row = checkIn.toEntity()
        var rejection: AppError? = null
        val stored = storageCall {
            transactions.execute {
                when {
                    dao.getById(row.habitId) == null -> rejection = AppError.NotFound("Habit not found")
                    dao.checked(row.habitId, row.date) -> Unit
                    else -> dao.insertCheckIn(row)
                }
            }
        }
        val rejected = rejection
        return when {
            stored is AppResult.Failure -> stored
            rejected != null -> AppResult.Failure(rejected)
            else -> AppResult.Success(Unit)
        }
    }

    /** Removing a check-in that does not exist is a no-op success. */
    override suspend fun removeCheckIn(checkIn: HabitCheckIn): AppResult<Unit> = storageCall {
        dao.deleteCheckIn(checkIn.habitId.value, checkIn.date.toString())
    }
}
