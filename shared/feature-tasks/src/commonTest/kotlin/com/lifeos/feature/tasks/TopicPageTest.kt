package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TopicPageTest {
    private val today = LocalDate(2026, 12, 20)
    private val topic = Topic(TopicId("p1"), "پروژه", LocalDate(2026, 1, 1))

    private fun t(id: String, topic: String?, status: TaskStatus = TaskStatus.TODO, due: LocalDate? = null) = Task(
        TaskId(id), "کار $id", TaskCategory.WORK, TaskPriority.MEDIUM,
        status = status, dueDate = due, topicId = topic?.let(::TopicId),
        completedOn = if (status == TaskStatus.COMPLETED) today else null,
    )

    @Test
    fun sixOfTenCompletedIsSixtyPercent() {
        val tasks = (1..10).map { t("t$it", "p1", if (it <= 6) TaskStatus.COMPLETED else TaskStatus.TODO) }
        val page = buildTopicPage(topic, tasks, today)
        assertEquals(60, page.stats.percent)
        assertEquals(10, page.tasks.size)
    }

    @Test
    fun topicWithoutTasksHasNoDataNotZeroPercent() {
        val page = buildTopicPage(topic, listOf(t("x", "p2")), today)
        assertNull(page.stats.percent)
        assertEquals(emptyList(), page.tasks)
    }

    @Test
    fun otherTopicsAndNoTopicTasksAreExcluded() {
        val page = buildTopicPage(topic, listOf(t("a", "p1"), t("b", "p2"), t("c", null)), today)
        assertEquals(listOf("a"), page.tasks.map { it.task.id.value })
        assertEquals(1, page.stats.totalCount)
    }

    @Test
    fun cancelledIsListedButNotCounted() {
        val page = buildTopicPage(topic, listOf(t("a", "p1"), t("b", "p1", TaskStatus.CANCELLED)), today)
        assertEquals(2, page.tasks.size)
        assertEquals(1, page.stats.totalCount)
    }

    @Test
    fun overdueAndNearestDeadlineComeFromStats() {
        val tasks = listOf(t("late", "p1", due = LocalDate(2026, 12, 1)), t("soon", "p1", due = LocalDate(2026, 12, 25)))
        val page = buildTopicPage(topic, tasks, today)
        assertEquals(1, page.stats.overdueCount)
        assertEquals(LocalDate(2026, 12, 25), page.stats.nearestDeadline)
        assertEquals(true, page.tasks.first().isOverdue)
    }
}
