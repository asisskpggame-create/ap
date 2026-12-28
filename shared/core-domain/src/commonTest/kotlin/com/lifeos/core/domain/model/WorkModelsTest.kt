package com.lifeos.core.domain.model

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WorkModelsTest {
    private val d = LocalDate(2026, 12, 19)

    private fun task(status: TaskStatus = TaskStatus.TODO, completedOn: LocalDate? = null, subtasks: List<Subtask> = emptyList()) =
        Task(TaskId("t"), "کار", category = TaskCategory.WORK, priority = TaskPriority.MEDIUM, status = status, completedOn = completedOn, subtasks = subtasks)

    // ---- Task ----
    @Test
    fun completedOnIsSetIfAndOnlyIfStatusIsCompleted() {
        assertNull(task().completedOn)
        assertTrue(task(TaskStatus.COMPLETED, d).isCompleted)
        assertFailsWith<IllegalArgumentException> { task(TaskStatus.COMPLETED, null) }
        for (s in listOf(TaskStatus.TODO, TaskStatus.IN_PROGRESS, TaskStatus.CANCELLED)) {
            assertFailsWith<IllegalArgumentException> { task(s, d) }
        }
    }

    @Test
    fun taskTitleMustNotBeBlankAndPriorityWeightsAreOrdered() {
        assertFailsWith<IllegalArgumentException> { Task(TaskId("t"), " ", category = TaskCategory.WORK, priority = TaskPriority.LOW) }
        val weights = TaskPriority.entries.map { it.weight }
        assertEquals(weights.sorted(), weights)
        assertEquals(listOf(1, 2, 3, 4), weights)
    }

    @Test
    fun subtaskCountsAreDerivedAndIdsUnique() {
        val t = task(subtasks = listOf(Subtask(SubtaskId("1"), "a", true), Subtask(SubtaskId("2"), "b")))
        assertEquals(1, t.completedSubtaskCount)
        assertEquals(2, t.subtasks.size)
        assertFailsWith<IllegalArgumentException> {
            task(subtasks = listOf(Subtask(SubtaskId("1"), "a"), Subtask(SubtaskId("1"), "b")))
        }
        assertFailsWith<IllegalArgumentException> { Subtask(SubtaskId("1"), " ") }
    }

    @Test
    fun taskLinksAreTypedIdsNotRecords() {
        val t = Task(TaskId("t"), "پرداخت قسط", category = TaskCategory.FINANCE, priority = TaskPriority.HIGH, linkedDebtId = DebtId("d1"), topicId = TopicId("tp"))
        assertEquals(DebtId("d1"), t.linkedDebtId)
        assertEquals(TopicId("tp"), t.topicId)
    }

    // ---- Topic ----
    @Test
    fun topicDatesAndTitleValidation() {
        Topic(TopicId("tp"), "دانشگاه", startDate = d)
        Topic(TopicId("tp"), "دانشگاه", startDate = d, endDate = d)
        assertFailsWith<IllegalArgumentException> { Topic(TopicId("tp"), "دانشگاه", startDate = d, endDate = LocalDate(2026, 12, 18)) }
        assertFailsWith<IllegalArgumentException> { Topic(TopicId("tp"), "", startDate = d) }
        assertFalse(Topic(TopicId("tp"), "x", startDate = d).isArchived)
    }

    // ---- Habit ----
    @Test
    fun habitHasNoStoredStreak_checkInsAreRecords() {
        val h = Habit(HabitId("h"), "ورزش", startDate = d)
        assertEquals(TaskCategory.HEALTH, h.category)
        assertEquals(HabitId("h"), HabitCheckIn(HabitId("h"), d).habitId)
        assertFailsWith<IllegalArgumentException> { Habit(HabitId("h"), " ", startDate = d) }
    }

    // ---- Reminder ----
    private fun reminder(
        trigger: Long = 1_800_000_000_000L,
        snooze: Int = 60,
        snoozedUntil: Long? = null,
        completedAt: Long? = null,
    ) = Reminder(ReminderId("r"), ReminderTarget.ForTask(TaskId("t")), "یادآور", trigger, snoozeMinutes = snooze, snoozedUntilEpochMillis = snoozedUntil, completedAtEpochMillis = completedAt)

    @Test
    fun reminderDefaultsAndDerivedFlags() {
        val r = reminder()
        assertEquals(ReminderRepeat.ONCE, r.repeat)
        assertEquals(60, r.snoozeMinutes)
        assertTrue(r.isEnabled)
        assertFalse(r.isSnoozed)
        assertFalse(r.isCompleted)
        assertTrue(reminder(snoozedUntil = 1_800_000_600_000L).isSnoozed)
        assertTrue(reminder(completedAt = 1_800_000_100_000L).isCompleted)
    }

    @Test
    fun reminderValidation() {
        assertFailsWith<IllegalArgumentException> { reminder(trigger = -1L) }
        assertFailsWith<IllegalArgumentException> { reminder(snooze = 0) }
        assertFailsWith<IllegalArgumentException> { reminder(snooze = 1441) }
        assertFailsWith<IllegalArgumentException> { reminder(snoozedUntil = 1L, completedAt = 2L) } // completed can't stay snoozed
        assertFailsWith<IllegalArgumentException> { Reminder(ReminderId("r"), ReminderTarget.DailyExpenseLog, " ", 1L) }
    }

    @Test
    fun reminderTargetsAreTyped() {
        val targets = listOf(
            ReminderTarget.ForTask(TaskId("t")), ReminderTarget.ForTopic(TopicId("tp")),
            ReminderTarget.ForDebt(DebtId("d")), ReminderTarget.ForHabit(HabitId("h")), ReminderTarget.DailyExpenseLog,
        )
        assertEquals(5, targets.toSet().size)
    }
}
