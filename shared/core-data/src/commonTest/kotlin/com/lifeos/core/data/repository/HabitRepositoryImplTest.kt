package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class HabitRepositoryImplTest {
    private val dao = FakeHabitDao()
    private val tx = DirectTransactions()
    private val repo = HabitRepositoryImpl(dao, tx)
    private val habit = Habit(HabitId("h1"), "ورزش", LocalDate(2026, 12, 1))
    private fun checkIn(day: Int, id: String = "h1") = HabitCheckIn(HabitId(id), LocalDate(2026, 12, day))

    @Test
    fun emptyListIsSuccess() = runTest {
        assertEquals(emptyList(), repo.getAll().getOrNull())
    }

    @Test
    fun upsertInsertsThenUpdates() = runTest {
        assertTrue(repo.upsert(habit).isSuccess)
        val archived = habit.copy(isArchived = true)
        assertTrue(repo.upsert(archived).isSuccess)
        assertEquals(1, dao.habitRows.size)
        assertEquals(listOf(archived), repo.getAll().getOrNull())
    }

    @Test
    fun checkInsAreReturnedOldestFirst() = runTest {
        repo.upsert(habit)
        repo.addCheckIn(checkIn(5))
        repo.addCheckIn(checkIn(2))
        assertEquals(listOf(checkIn(2), checkIn(5)), repo.getCheckIns(HabitId("h1")).getOrNull())
    }

    @Test
    fun checkingInTwiceOnTheSameDayIsANoOp() = runTest {
        repo.upsert(habit)
        assertTrue(repo.addCheckIn(checkIn(3)).isSuccess)
        assertTrue(repo.addCheckIn(checkIn(3)).isSuccess)
        assertEquals(1, dao.checkInRows.size)
    }

    @Test
    fun checkInForUnknownHabitIsNotFound() = runTest {
        val failure = assertIs<AppResult.Failure>(repo.addCheckIn(checkIn(3, id = "nope")))
        assertIs<AppError.NotFound>(failure.error)
        assertTrue(dao.checkInRows.isEmpty())
    }

    @Test
    fun removeCheckInDeletesOnlyThatDay() = runTest {
        repo.upsert(habit)
        repo.addCheckIn(checkIn(1))
        repo.addCheckIn(checkIn(2))
        assertTrue(repo.removeCheckIn(checkIn(1)).isSuccess)
        assertEquals(listOf(checkIn(2)), repo.getCheckIns(HabitId("h1")).getOrNull())
    }

    @Test
    fun removingAMissingCheckInIsSuccess() = runTest {
        assertTrue(repo.removeCheckIn(checkIn(9)).isSuccess)
    }

    @Test
    fun unknownHabitHasNoCheckIns() = runTest {
        assertEquals(emptyList(), repo.getCheckIns(HabitId("nope")).getOrNull())
    }

    @Test
    fun addCheckInRunsInsideATransaction() = runTest {
        repo.upsert(habit)
        repo.addCheckIn(checkIn(1))
        assertEquals(1, tx.calls)
    }

    @Test
    fun storageErrorBecomesFailureWithoutLeakingDetails() = runTest {
        dao.failWith = IllegalStateException("card 6037-1234 amount 5000")
        val failure = assertIs<AppResult.Failure>(repo.getAll())
        val error = assertIs<AppError.Storage>(failure.error)
        assertTrue("6037" !in error.message && "5000" !in error.message)
        assertIs<AppResult.Failure>(repo.upsert(habit))
        assertIs<AppResult.Failure>(repo.addCheckIn(checkIn(1)))
        assertIs<AppResult.Failure>(repo.removeCheckIn(checkIn(1)))
    }
}
