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
import kotlin.test.assertTrue

class RescheduleRemindersTest {
    private class Scheduler : ReminderScheduler {
        val scheduled = mutableListOf<Reminder>()
        override fun schedule(reminder: Reminder) { scheduled += reminder }
        override fun cancel(id: ReminderId) = Unit
    }

    private class Repo(val items: List<Reminder>, val fail: Boolean = false) : ReminderRepository {
        override suspend fun getAll(): AppResult<List<Reminder>> =
            if (fail) AppResult.Failure(AppError.Storage("read failed")) else AppResult.Success(items)
        override suspend fun getById(id: ReminderId): AppResult<Reminder> = AppResult.Failure(AppError.NotFound("n/a"))
        override suspend fun upsert(reminder: Reminder): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun delete(id: ReminderId): AppResult<Unit> = AppResult.Success(Unit)
    }

    private fun r(id: String) = Reminder(ReminderId(id), ReminderTarget.DailyExpenseLog, "یادآور", 1_000L)

    @Test
    fun everyStoredReminderIsHandedToTheScheduler() = runTest {
        val s = Scheduler()
        val result = rescheduleAllReminders(Repo(listOf(r("a"), r("b").copy(isEnabled = false))), s)
        assertEquals(2, result.getOrNull())
        assertEquals(listOf(ReminderId("a"), ReminderId("b")), s.scheduled.map { it.id })
    }

    @Test
    fun emptyStoreIsSuccessWithZero() = runTest {
        assertEquals(0, rescheduleAllReminders(Repo(emptyList()), Scheduler()).getOrNull())
    }

    @Test
    fun readFailureSchedulesNothing() = runTest {
        val s = Scheduler()
        assertTrue(!rescheduleAllReminders(Repo(listOf(r("a")), fail = true), s).isSuccess)
        assertTrue(s.scheduled.isEmpty())
    }
}
