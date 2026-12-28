package com.lifeos.core.domain.topic

import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TopicDashboardStatsTest {
    private val today = LocalDate(2026, 12, 19)
    private val topic = TopicId("t")

    private fun task(
        id: String,
        status: TaskStatus = TaskStatus.TODO,
        due: LocalDate? = null,
        topicId: TopicId? = topic,
    ) = Task(
        id = TaskId(id), title = "t$id", category = TaskCategory.WORK, priority = TaskPriority.MEDIUM,
        status = status, dueDate = due, topicId = topicId,
        completedOn = if (status == TaskStatus.COMPLETED) today else null,
    )

    @Test
    fun noTasksMeansNoPercentNotZero() {
        val s = topicDashboardStats(topic, emptyList(), today)
        assertEquals(0, s.totalCount)
        assertNull(s.percent)
        assertNull(s.nearestDeadline)
    }

    @Test
    fun sixOfTenCompletedIsExactlySixtyPercent() { // legacy regression 10
        val tasks = (1..6).map { task("c$it", TaskStatus.COMPLETED) } + (1..4).map { task("o$it") }
        val s = topicDashboardStats(topic, tasks, today)
        assertEquals(10, s.totalCount)
        assertEquals(6, s.completedCount)
        assertEquals(60, s.percent)
    }

    @Test
    fun overdueCountsOnlyOpenTasksDueBeforeToday() {
        val tasks = listOf(
            task("1", due = LocalDate(2026, 12, 18)),
            task("2", due = LocalDate(2026, 12, 19)),
            task("3", TaskStatus.COMPLETED, due = LocalDate(2026, 12, 1)),
            task("4"),
        )
        assertEquals(1, topicDashboardStats(topic, tasks, today).overdueCount)
    }

    @Test
    fun nearestDeadlineIsEarliestOpenDueTodayOrLater() {
        val tasks = listOf(
            task("1", due = LocalDate(2026, 12, 18)),
            task("2", due = LocalDate(2026, 12, 25)),
            task("3", due = LocalDate(2026, 12, 21)),
            task("4", TaskStatus.COMPLETED, due = LocalDate(2026, 12, 19)),
        )
        assertEquals(LocalDate(2026, 12, 21), topicDashboardStats(topic, tasks, today).nearestDeadline)
    }

    @Test
    fun cancelledAndOtherTopicTasksAreIgnored() {
        val tasks = listOf(
            task("1", TaskStatus.COMPLETED),
            task("2", TaskStatus.CANCELLED),
            task("3", topicId = TopicId("other")),
            task("4", topicId = null),
        )
        val s = topicDashboardStats(topic, tasks, today)
        assertEquals(1, s.totalCount)
        assertEquals(100, s.percent)
    }
}
