package com.lifeos.feature.dashboard

import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class TasksTodayCardTest {
    private val today = LocalDate(2026, 12, 20)
    private val yesterday = LocalDate(2026, 12, 19)
    private val tomorrow = LocalDate(2026, 12, 21)

    private fun task(id: String, status: TaskStatus = TaskStatus.TODO, due: LocalDate? = null, done: LocalDate? = null) = Task(
        id = TaskId(id), title = "t$id", category = TaskCategory.WORK, priority = TaskPriority.MEDIUM,
        status = status, dueDate = due,
        completedOn = if (status == TaskStatus.COMPLETED) (done ?: yesterday) else null,
    )

    @Test
    fun noTasksIsNoDataNotZero() {
        assertEquals(CardState.NoData, buildTasksTodayCard(emptyList(), today).state)
        assertEquals(DashboardCardId.TASKS_TODAY, buildTasksTodayCard(emptyList(), today).id)
    }

    @Test
    fun onlyCancelledTasksIsNoData() {
        val card = buildTasksTodayCard(listOf(task("a", TaskStatus.CANCELLED, due = today)), today)
        assertEquals(CardState.NoData, card.state)
    }

    @Test
    fun tasksExistButNoneDueIsARealZero() {
        val card = buildTasksTodayCard(listOf(task("a", due = tomorrow), task("b")), today)
        assertEquals(CardState.Ready(TasksTodayData(0, 0, 0)), card.state)
    }

    @Test
    fun countsOpenDueTodayOverdueAndCompletedToday() {
        val tasks = listOf(
            task("due1", due = today),
            task("due2", TaskStatus.IN_PROGRESS, due = today),
            task("late", due = yesterday),
            task("future", due = tomorrow),
            task("doneToday", TaskStatus.COMPLETED, due = today, done = today),
            task("doneBefore", TaskStatus.COMPLETED, due = yesterday, done = yesterday),
            task("cancelled", TaskStatus.CANCELLED, due = today),
        )
        val card = buildTasksTodayCard(tasks, today)
        // the completed task that was due today is NOT open, so it is not in dueToday; it is in completedToday
        assertEquals(CardState.Ready(TasksTodayData(dueToday = 2, overdue = 1, completedToday = 1)), card.state)
    }
}
