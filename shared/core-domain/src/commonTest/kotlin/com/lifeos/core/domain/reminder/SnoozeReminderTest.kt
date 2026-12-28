package com.lifeos.core.domain.reminder

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.model.ReminderTarget
import com.lifeos.core.domain.repository.ReminderRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SnoozeReminderTest {
    private class Scheduler : ReminderScheduler {
        val scheduled = mutableListOf<Reminder>()
        override fun schedule(reminder: Reminder) { scheduled += reminder }
        override fun cancel(id: ReminderId) = Unit
    }

    private class Repo(initial: Reminder?, val failUpsert: Boolean = false) : ReminderRepository {
        val rows = listOfNotNull(initial).associateBy { it.id }.toMutableMap()
        override suspend fun getAll(): AppResult<List<Reminder>> = AppResult.Success(rows.values.toList())
        override suspend fun getById(id: ReminderId): AppResult<Reminder> =
            rows[id]?.let { AppResult.Success(it) } ?: AppResult.Failure(AppError.NotFound("Reminder not found"))
        override suspend fun upsert(reminder: Reminder): AppResult<Unit> {
            if (failUpsert) return AppResult.Failure(AppError.Storage("write failed"))
            rows[reminder.id] = reminder
            return AppResult.Success(Unit)
        }
        override suspend fun delete(id: ReminderId): AppResult<Unit> { rows.remove(id); return AppResult.Success(Unit) }
    }

    private val id = ReminderId("r1")
    private fun r() = Reminder(id, ReminderTarget.DailyExpenseLog, "یادآور", 1_000L, snoozeMinutes = 10)
    private val now = 5_000_000L

    @Test
    fun savesTheSnoozeThenSchedulesItsTime() = runTest {
        val repo = Repo(r()); val s = Scheduler()
        assertTrue(SnoozeReminder(repo, s).snooze(id, now).isSuccess)
        assertEquals(now + 600_000L, repo.rows.getValue(id).snoozedUntilEpochMillis)
        assertEquals(now + 600_000L, s.scheduled.single().effectiveTriggerAtEpochMillis())
    }

    @Test
    fun failedSaveSchedulesNothing() = runTest {
        val s = Scheduler()
        val result = SnoozeReminder(Repo(r(), failUpsert = true), s).snooze(id, now)
        assertIs<AppError.Storage>((result as AppResult.Failure).error)
        assertTrue(s.scheduled.isEmpty())
    }

    @Test
    fun completedReminderIsNotRevived() = runTest {
        val done = r().copy(completedAtEpochMillis = 2_000L)
        val repo = Repo(done); val s = Scheduler()
        assertTrue(SnoozeReminder(repo, s).snooze(id, now).isSuccess)
        assertEquals(done, repo.rows.getValue(id))
        assertTrue(s.scheduled.isEmpty())
    }

    @Test
    fun unknownReminderIsNotFound() = runTest {
        val result = SnoozeReminder(Repo(null), Scheduler()).snooze(id, now)
        assertIs<AppError.NotFound>((result as AppResult.Failure).error)
    }
}
