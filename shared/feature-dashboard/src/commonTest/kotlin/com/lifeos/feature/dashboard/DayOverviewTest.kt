package com.lifeos.feature.dashboard

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.planner.*
import kotlin.test.*
import kotlinx.datetime.LocalDate

class DayOverviewTest {
    private val today = LocalDate(2026, 12, 27)
    private val yesterday = Dates.plusDays(today, -1)
    private val tomorrow = Dates.plusDays(today, 1)
    private val routine = Habit(HabitId("h"), "تمرین", yesterday)
    private val work = Task(TaskId("t"), "گزارش", TaskCategory.WORK, TaskPriority.HIGH, dueDate = today)
    private val event = CalendarEvent("e", "جلسه", yesterday, 600, 630, frequency = Frequency.DAILY)
    private val history = mapOf(routine.id to setOf(today))

    @Test fun reminderQueueIgnoresBankTargetsAndHonoursSnoozes() {
        val queue = PersonalQueue()
        val task = Reminder(ReminderId("task"), ReminderTarget.ForTask(work.id), "کار", 100)
        val habit = Reminder(ReminderId("habit"), ReminderTarget.ForHabit(routine.id), "عادت", 200)
        queue.schedule(task)
        queue.schedule(habit)
        queue.schedule(task.copy(id = ReminderId("expense"), target = ReminderTarget.DailyExpenseLog))
        queue.schedule(task.copy(id = ReminderId("debt"), target = ReminderTarget.ForDebt(DebtId("d"))))
        queue.schedule(task.copy(snoozedUntilEpochMillis = 300))
        assertEquals(listOf(habit.id, task.id), queue.ordered().map { it.id })
        queue.schedule(habit.copy(completedAtEpochMillis = 250))
        assertEquals(task.id, queue.ordered().single().id)
        queue.cancel(task.id)
        assertTrue(queue.ordered().isEmpty())
    }

    @Test fun emptyDayHasNoFakeProgress() {
        val day = dayOverview(today, emptyList(), emptyList(), emptyMap(), emptyList(), emptyList())
        assertEquals(0, day.total)
        assertNull(day.tasks)
        assertNull(day.habits)
        assertNull(day.focus(today, 540, emptyMap()))
        assertEquals(0, day.week.first().date.weekIndex())
    }

    @Test fun imminentAndOngoingMeetingsGiveWayToWorkAtEnd() {
        val day = dayOverview(today, listOf(work), emptyList(), emptyMap(), emptyList(), listOf(event))
        assertIs<Focus.Work>(day.focus(today, 569, emptyMap()))
        assertIs<Focus.Meeting>(day.focus(today, 570, emptyMap()))
        assertIs<Focus.Meeting>(day.focus(today, 629, emptyMap()))
        assertIs<Focus.Work>(day.focus(today, 630, emptyMap()))
    }

    @Test fun cancelledAndArchivedItemsNeverInflateProgress() {
        val done = work.copy(status = TaskStatus.COMPLETED, completedOn = today)
        val tasks = listOf(done, work.copy(id = TaskId("x"), status = TaskStatus.CANCELLED))
        val habits = listOf(routine, routine.copy(id = HabitId("a"), isArchived = true))
        val day = dayOverview(today, tasks, habits, history, emptyList(), emptyList())
        assertEquals(2, day.completed)
        assertEquals(2, day.total)
        assertEquals(0, day.week.single { it.date == today }.count)
        assertNull(day.focus(today, 540, history))
    }

    @Test fun exceptionsAndFutureStartsAreRespected() {
        val day = dayOverview(today, emptyList(), listOf(routine.copy(startDate = tomorrow)), emptyMap(),
            emptyList(), listOf(event.copy(excluded = setOf(today))))
        assertEquals(tomorrow, day.agenda.first().day)
        assertEquals(6, day.agenda.size)
        assertNull(day.focus(today, 600, emptyMap()))
    }

    @Test fun overdueBeforeTodaysWorkAndUnscheduled() {
        val late = work.copy(id = TaskId("late"), dueDate = yesterday)
        val day = dayOverview(today, listOf(work.copy(id = TaskId("n"), dueDate = null), work, late),
            listOf(routine), emptyMap(), emptyList(), emptyList())
        assertEquals(late, day.work.first())
        assertEquals(1, day.tasks?.overdue)
        assertEquals(2, day.total)
        assertEquals(Focus.Work(late), day.focus(today, 540, emptyMap()))
    }

    @Test fun foldersHiddenAndCompletedGoalsYieldToHabits() {
        val goal = Topic(TopicId("p"), "هدف", yesterday, endDate = today)
        val done = work.copy(topicId = goal.id, completedOn = today, status = TaskStatus.COMPLETED)
        val day = dayOverview(today, listOf(done), listOf(routine), emptyMap(),
            listOf(goal, Topic(TopicId("f"), "خانه", today, isFolder = true)), emptyList())
        assertEquals(100, day.topics.single().stats.percent)
        assertEquals(Focus.Routine(routine), day.focus(today, 540, emptyMap()))
    }
}
