package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.HabitId
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.model.ReminderRepeat
import com.lifeos.core.domain.model.ReminderTarget
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TopicId
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ReminderRepositoryImplTest {
    private val dao = FakeReminderDao()
    private val repo = ReminderRepositoryImpl(dao)

    private fun reminder(id: String = "r1", target: ReminderTarget = ReminderTarget.DailyExpenseLog, at: Long = 1_000L) =
        Reminder(ReminderId(id), target, "یادآور", at)

    @Test
    fun emptyListIsSuccess() = runTest {
        assertEquals(emptyList(), repo.getAll().getOrNull())
    }

    @Test
    fun everyTargetTypeSurvivesARoundTrip() = runTest {
        val targets = listOf(
            ReminderTarget.ForTask(TaskId("t1")),
            ReminderTarget.ForTopic(TopicId("p1")),
            ReminderTarget.ForDebt(DebtId("d1")),
            ReminderTarget.ForHabit(HabitId("h1")),
            ReminderTarget.DailyExpenseLog,
        )
        targets.forEachIndexed { i, target ->
            val r = reminder("r$i", target)
            assertTrue(repo.upsert(r).isSuccess)
            assertEquals(r, repo.getById(ReminderId("r$i")).getOrNull())
        }
    }

    @Test
    fun snoozeAndRepeatSettingsArePersisted() = runTest {
        val r = reminder().copy(repeat = ReminderRepeat.WEEKLY, snoozeMinutes = 15, snoozedUntilEpochMillis = 5_000L)
        repo.upsert(r)
        assertEquals(r, repo.getById(ReminderId("r1")).getOrNull())
    }

    @Test
    fun completedReminderKeepsItsCompletionTime() = runTest {
        val r = reminder().copy(completedAtEpochMillis = 9_000L, isEnabled = false)
        repo.upsert(r)
        assertEquals(r, repo.getById(ReminderId("r1")).getOrNull())
    }

    @Test
    fun upsertAgainUpdatesInPlace() = runTest {
        repo.upsert(reminder())
        val moved = reminder(at = 2_000L)
        assertTrue(repo.upsert(moved).isSuccess)
        assertEquals(1, dao.rows.size)
        assertEquals(moved, repo.getById(ReminderId("r1")).getOrNull())
    }

    @Test
    fun getAllIsOrderedByTriggerTime() = runTest {
        repo.upsert(reminder("a", at = 3_000L))
        repo.upsert(reminder("b", at = 1_000L))
        assertEquals(listOf("b", "a"), repo.getAll().getOrNull().orEmpty().map { it.id.value })
    }

    @Test
    fun missingReminderIsNotFound() = runTest {
        val failure = assertIs<AppResult.Failure>(repo.getById(ReminderId("nope")))
        assertIs<AppError.NotFound>(failure.error)
    }

    @Test
    fun deleteRemovesTheReminder() = runTest {
        repo.upsert(reminder())
        assertTrue(repo.delete(ReminderId("r1")).isSuccess)
        assertTrue(dao.rows.isEmpty())
    }

    @Test
    fun corruptRowBecomesStorageFailureNotACrash() = runTest {
        repo.upsert(reminder())
        dao.rows["r1"] = dao.rows.getValue("r1").copy(targetType = "BAD")
        val failure = assertIs<AppResult.Failure>(repo.getById(ReminderId("r1")))
        assertIs<AppError.Storage>(failure.error)
    }

    @Test
    fun storageErrorBecomesFailureWithoutLeakingDetails() = runTest {
        dao.failWith = IllegalStateException("amount 5000")
        val failure = assertIs<AppResult.Failure>(repo.getAll())
        val error = assertIs<AppError.Storage>(failure.error)
        assertTrue("5000" !in error.message)
        assertIs<AppResult.Failure>(repo.upsert(reminder()))
        assertIs<AppResult.Failure>(repo.delete(ReminderId("r1")))
    }
}
