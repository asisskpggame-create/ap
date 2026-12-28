package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TaskListTest {
    private val today = LocalDate(2026, 12, 20)

    private fun t(
        id: String,
        priority: TaskPriority = TaskPriority.MEDIUM,
        due: LocalDate? = null,
        status: TaskStatus = TaskStatus.TODO,
        topic: String? = null,
        title: String = "کار $id",
        description: String = "",
    ) = Task(
        TaskId(id), title, TaskCategory.WORK, priority, description, status, due,
        topicId = topic?.let(::TopicId),
        completedOn = if (status == TaskStatus.COMPLETED) today else null,
    )

    private fun ids(items: List<TaskListItem>) = items.map { it.task.id.value }

    @Test
    fun overdueFirstThenPriorityThenDueDateThenNoDueDate() {
        val list = buildTaskList(
            listOf(
                t("noDue", TaskPriority.URGENT),
                t("late", TaskPriority.LOW, LocalDate(2026, 12, 1)),
                t("soon", TaskPriority.HIGH, LocalDate(2026, 12, 21)),
                t("later", TaskPriority.HIGH, LocalDate(2026, 12, 30)),
            ),
            TaskFilter(), today,
        )
        assertEquals(listOf("late", "noDue", "soon", "later"), ids(list))
    }

    @Test
    fun completedAndCancelledAreLastAndNeverOverdue() {
        val list = buildTaskList(
            listOf(
                t("done", TaskPriority.URGENT, LocalDate(2026, 1, 1), TaskStatus.COMPLETED),
                t("open", TaskPriority.LOW),
                t("cancelled", TaskPriority.URGENT, LocalDate(2026, 1, 1), TaskStatus.CANCELLED),
            ),
            TaskFilter(), today,
        )
        assertEquals(listOf("open", "cancelled", "done"), ids(list))
        assertFalse(list.any { it.task.status != TaskStatus.TODO && it.isOverdue })
    }

    @Test
    fun dueTodayIsNotOverdue() {
        val item = buildTaskList(listOf(t("a", due = today)), TaskFilter(), today).single()
        assertFalse(item.isOverdue)
    }

    @Test
    fun filtersByTopicStatusAndQuery() {
        val tasks = listOf(
            t("a", topic = "p1", title = "خرید نان"),
            t("b", topic = "p2"),
            t("c", topic = "p1", status = TaskStatus.COMPLETED, description = "نان سنگک"),
        )
        assertEquals(setOf("a", "c"), ids(buildTaskList(tasks, TaskFilter(topicId = TopicId("p1")), today)).toSet())
        assertEquals(listOf("c"), ids(buildTaskList(tasks, TaskFilter(statuses = setOf(TaskStatus.COMPLETED)), today)))
        assertEquals(setOf("a", "c"), ids(buildTaskList(tasks, TaskFilter(query = "  نان "), today)).toSet())
    }

    @Test
    fun emptyInputGivesEmptyList() = assertTrue(buildTaskList(emptyList(), TaskFilter(), today).isEmpty())
}
