package com.lifeos.feature.tasks

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.habit.*
import com.lifeos.core.domain.planner.plannerEnd
import kotlin.test.*
import kotlinx.datetime.LocalDate

class PlanningTest {
    private val saturday = LocalDate(2026, 12, 26)
    private fun day(index: Int) = Dates.plusDays(saturday, index)
    private val habit = Habit(HabitId("h"), "ورزش", saturday, weekdays = setOf(0, 2, 4))
    private val goal = Topic(TopicId("g"), "یادگیری", saturday, endDate = day(7), tag = "کلاس ۲")
    private val task = Task(TaskId("t"), "مطالعه", TaskCategory.STUDY, TaskPriority.HIGH, topicId = goal.id)

    @Test fun weekStartsSaturdayAndSpansYearBoundary() {
        assertEquals((0..6).map(::day), weekDays(day(6)))
        assertEquals(day(7), weekDays(day(7)).first())
    }

    @Test fun restDaysAndAnUnfinishedTodayDoNotResetStreak() {
        val history = setOf(day(0), day(2), day(4), day(9))
        assertEquals(HabitProgress(3, 3, 3, 3, 3), habit.progress(history, day(6)))
        assertEquals(HabitProgress(3, 3, 3, 4, 3), habit.progress(history, day(7)))
        assertEquals(0, habit.progress(history, day(8)).streak)
        assertEquals(HabitProgress(1, 3, 4, 5, 4), habit.progress(history, day(9)))
    }

    @Test fun weeklyScheduleGuards() {
        assertFailsWith<IllegalArgumentException> { habit.copy(weekdays = emptySet()) }
        assertFailsWith<IllegalArgumentException> { habit.copy(weekdays = setOf(7)) }
        assertFalse(habit.canRecord(day(-7), saturday))
        assertFalse(habit.canRecord(day(1), day(2)))
        assertFalse(habit.canRecord(day(2), saturday))
        assertFalse(habit.copy(isArchived = true).canRecord(saturday, saturday))
        assertTrue(habit.canRecord(saturday, day(2)))
        assertEquals(0, habit.progress(emptySet(), day(-1)).recentPlanned)
    }

    @Test fun rollingThirtyDaysAndLifetimeBest() {
        val daily = habit.copy(weekdays = (0..6).toSet())
        val history = (-2..40).map(::day).toSet() - day(32)
        assertEquals(HabitProgress(8, 32, 29, 30, 40), daily.progress(history, day(40)))
        val weekly = habit.copy(weekdays = setOf(0))
        assertEquals(6, weekly.progress(history, day(40)).streak)
    }

    @Test fun goalStatsIgnoreCancelledAndForeignTasks() {
        val tasks = listOf(task.copy(dueDate = saturday),
            task.copy(id = TaskId("d"), status = TaskStatus.COMPLETED, completedOn = saturday),
            task.copy(id = TaskId("x"), status = TaskStatus.CANCELLED),
            task.copy(id = TaskId("f"), topicId = null))
        val stats = buildTopicPage(goal, tasks, day(1)).stats
        assertEquals(50, stats.percent)
        assertEquals(1, stats.overdueCount)
        assertNull(buildTopicPage(goal, emptyList(), day(1)).stats.percent)
    }

    @Test fun checklistOnlyChangesSelectedLine() {
        val source = goal.copy(description = "# فصل اول\n\n- [ ] مطالعه\n- [ ] مطالعه\nمتن")
        val lines = source.noteLines()
        assertEquals(4, lines.size)
        assertEquals(NoteKind.HEADING, lines.first().kind)
        val updated = source.toggleLine(lines[2])
        assertEquals("# فصل اول\n\n- [ ] مطالعه\n- [x] مطالعه\nمتن", updated.description)
        assertEquals(updated, updated.toggleLine(lines[2]))
        assertEquals(source, updated.toggleLine(updated.noteLines()[2]))
    }

    @Test fun persianSearchIncludesTagsAndSubtasks() {
        assertTrue(goal.matches("كلاس 2"))
        assertTrue(goal.matches("يادگيري"))
        val nested = task.copy(subtasks = listOf(Subtask(SubtaskId("s"), "پیش‌نویس ۳")))
        assertEquals(1, buildTaskList(listOf(nested), TaskFilter(query = "پیش نویس 3"), saturday).size)
    }

    @Test fun taskViewsRespectStatusAndWeekCutoff() {
        fun row(id: Int) = task.copy(id = TaskId(id.toString()), dueDate = day(id))
        val tasks = listOf(row(-1), row(0).copy(isMajorMission = true), row(6).copy(status = TaskStatus.IN_PROGRESS),
            row(7), row(2).copy(status = TaskStatus.CANCELLED), task)
        fun ids(view: TaskView) = buildTaskList(tasks, TaskFilter(view = view), saturday).map { it.task.id.value }.toSet()
        assertEquals(setOf("0","6"), ids(TaskView.WEEK))
        assertEquals(setOf("0"), ids(TaskView.TODAY))
        assertEquals(setOf("0"), ids(TaskView.MAJOR))
        assertEquals(setOf("6"), ids(TaskView.ACTIVE))
        assertEquals(setOf("-1"), ids(TaskView.LATE))
        assertEquals(setOf("t"), ids(TaskView.UNDATED))
        assertEquals(setOf("2"), ids(TaskView.CANCELLED))
    }

    @Test fun deadlineStaysInSupportedCalendar() {
        val zone = Dates.DEFAULT_ZONE
        assertEquals(DueDateParse.Invalid, parseDueDate("۱۴۰۹/۱/۱", zone, 0))
        assertEquals(DueDateParse.Invalid, parseDueDate("۱۴۰۵/۱/۱abc", zone, 0))
        assertEquals(DueDateParse.Valid(plannerEnd), parseDueDate("۱۴۰۸/۱۲/۳۰", zone, 0))
    }
}
