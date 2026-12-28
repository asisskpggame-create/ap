package com.lifeos.core.domain.task

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Reminder
import com.lifeos.core.domain.model.ReminderId
import com.lifeos.core.domain.model.ReminderTarget
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.model.TopicId
import com.lifeos.core.domain.reminder.ReminderScheduler
import com.lifeos.core.domain.repository.ReminderRepository
import com.lifeos.core.domain.repository.TaskRepository
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class FakeScheduler : ReminderScheduler {
    val cancelled = mutableListOf<ReminderId>()
    override fun schedule(reminder: Reminder) = Unit
    override fun cancel(id: ReminderId) { cancelled += id }
}

internal class FakeTasks(vararg initial: Task, var failUpsert: Boolean = false) : TaskRepository {
    val rows = initial.associateBy { it.id }.toMutableMap()
    override suspend fun getAll() = AppResult.Success(rows.values.toList())
    override suspend fun getByTopic(topicId: TopicId) = AppResult.Success(rows.values.filter { it.topicId == topicId })
    override suspend fun getById(id: TaskId): AppResult<Task> =
        rows[id]?.let { AppResult.Success(it) } ?: AppResult.Failure(AppError.NotFound("Task not found"))
    override suspend fun upsert(task: Task): AppResult<Unit> {
        if (failUpsert) return AppResult.Failure(AppError.Storage("write failed"))
        rows[task.id] = task
        return AppResult.Success(Unit)
    }
    override suspend fun delete(id: TaskId): AppResult<Unit> { rows.remove(id); return AppResult.Success(Unit) }
}

internal class FakeReminders(vararg initial: Reminder, var failGetAll: Boolean = false) : ReminderRepository {
    val rows = initial.associateBy { it.id }.toMutableMap()
    override suspend fun getAll(): AppResult<List<Reminder>> =
        if (failGetAll) AppResult.Failure(AppError.Storage("read failed")) else AppResult.Success(rows.values.toList())
    override suspend fun getById(id: ReminderId): AppResult<Reminder> =
        rows[id]?.let { AppResult.Success(it) } ?: AppResult.Failure(AppError.NotFound("Reminder not found"))
    override suspend fun upsert(reminder: Reminder): AppResult<Unit> { rows[reminder.id] = reminder; return AppResult.Success(Unit) }
    override suspend fun delete(id: ReminderId): AppResult<Unit> { rows.remove(id); return AppResult.Success(Unit) }
}

class TaskCompletionTest {
    private val today = LocalDate(2026, 12, 20)
    private val now = 1_800_000_000_000L
    private val t1 = TaskId("t1")

    private fun task(id: TaskId = t1) = Task(id, "کار", TaskCategory.WORK, TaskPriority.MEDIUM)
    private fun reminder(id: String, target: ReminderTarget = ReminderTarget.ForTask(t1)) =
        Reminder(ReminderId(id), target, "یادآور", 1_000L)

    private fun usecase(tasks: FakeTasks, reminders: FakeReminders, scheduler: FakeScheduler) =
        TaskCompletion(tasks, reminders, scheduler)

    @Test
    fun completingCancelsOnlyThatTasksReminders() = runTest {
        val scheduler = FakeScheduler()
        val reminders = FakeReminders(
            reminder("a"), reminder("b"),
            reminder("other", ReminderTarget.ForTask(TaskId("t2"))),
            reminder("daily", ReminderTarget.DailyExpenseLog),
        )
        val result = usecase(FakeTasks(task()), reminders, scheduler).complete(t1, today, now)
        assertTrue(result.isSuccess)
        assertEquals(setOf(ReminderId("a"), ReminderId("b")), scheduler.cancelled.toSet())
        assertNull(reminders.rows.getValue(ReminderId("other")).completedAtEpochMillis)
        assertNull(reminders.rows.getValue(ReminderId("daily")).completedAtEpochMillis)
    }

    @Test
    fun taskBecomesCompletedAndRemindersAreSavedCompletedWithSnoozeCleared() = runTest {
        val tasks = FakeTasks(task())
        val snoozed = reminder("a").copy(snoozedUntilEpochMillis = 9_000L)
        val reminders = FakeReminders(snoozed)
        usecase(tasks, reminders, FakeScheduler()).complete(t1, today, now)
        assertEquals(TaskStatus.COMPLETED, tasks.rows.getValue(t1).status)
        assertEquals(today, tasks.rows.getValue(t1).completedOn)
        val saved = reminders.rows.getValue(ReminderId("a"))
        assertEquals(now, saved.completedAtEpochMillis)
        assertNull(saved.snoozedUntilEpochMillis)
    }

    @Test
    fun unknownTaskFailsAndCancelsNothing() = runTest {
        val scheduler = FakeScheduler()
        val result = usecase(FakeTasks(), FakeReminders(reminder("a")), scheduler).complete(t1, today, now)
        assertIs<AppError.NotFound>((result as AppResult.Failure).error)
        assertTrue(scheduler.cancelled.isEmpty())
    }

    @Test
    fun failedTaskSaveKeepsAlarmsRinging() = runTest {
        val scheduler = FakeScheduler()
        val reminders = FakeReminders(reminder("a"))
        val result = usecase(FakeTasks(task(), failUpsert = true), reminders, scheduler).complete(t1, today, now)
        assertIs<AppError.Storage>((result as AppResult.Failure).error)
        assertTrue(scheduler.cancelled.isEmpty())
        assertNull(reminders.rows.getValue(ReminderId("a")).completedAtEpochMillis)
    }

    @Test
    fun failedReminderReadChangesNothing() = runTest {
        val tasks = FakeTasks(task())
        val result = usecase(tasks, FakeReminders(failGetAll = true), FakeScheduler()).complete(t1, today, now)
        assertTrue(!result.isSuccess)
        assertEquals(TaskStatus.TODO, tasks.rows.getValue(t1).status)
    }

    @Test
    fun completingTwiceKeepsFirstDateAndIsHarmless() = runTest {
        val tasks = FakeTasks(task())
        val uc = usecase(tasks, FakeReminders(reminder("a")), FakeScheduler())
        uc.complete(t1, today, now)
        val second = uc.complete(t1, LocalDate(2026, 12, 25), now + 1)
        assertTrue(second.isSuccess)
        assertEquals(today, tasks.rows.getValue(t1).completedOn)
    }

    @Test
    fun taskWithoutRemindersJustCompletes() = runTest {
        val scheduler = FakeScheduler()
        assertTrue(usecase(FakeTasks(task()), FakeReminders(), scheduler).complete(t1, today, now).isSuccess)
        assertTrue(scheduler.cancelled.isEmpty())
    }
}
