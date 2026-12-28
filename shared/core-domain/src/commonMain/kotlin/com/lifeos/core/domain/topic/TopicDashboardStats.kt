package com.lifeos.core.domain.topic

import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate

/**
 * Progress of one topic computed from REAL tasks only (ROADMAP P4-1).
 * CANCELLED tasks are ignored. [percent] is whole percent rounded down, and null when the topic has no tasks
 * ("no data", never a fake 0%). [overdueCount] counts open tasks due before today; [nearestDeadline] is the
 * earliest due date (today or later) among open tasks.
 */
data class TopicDashboardStats(
    val totalCount: Int,
    val completedCount: Int,
    val percent: Int?,
    val overdueCount: Int,
    val nearestDeadline: LocalDate?,
)

fun topicDashboardStats(topicId: TopicId, tasks: List<Task>, today: LocalDate): TopicDashboardStats {
    val counted = tasks.filter { it.topicId == topicId && it.status != TaskStatus.CANCELLED }
    val completed = counted.count { it.isCompleted }
    val open = counted.filter { !it.isCompleted }
    return TopicDashboardStats(
        totalCount = counted.size,
        completedCount = completed,
        percent = if (counted.isEmpty()) null else completed * 100 / counted.size,
        overdueCount = open.count { it.dueDate != null && it.dueDate < today },
        nearestDeadline = open.mapNotNull { it.dueDate }.filter { it >= today }.minOrNull(),
    )
}
