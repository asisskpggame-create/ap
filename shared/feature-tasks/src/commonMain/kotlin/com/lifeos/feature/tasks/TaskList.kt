package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.model.TopicId
import com.lifeos.core.common.calendar.CalendarDateEngine
import kotlinx.datetime.LocalDate

enum class TaskView { ALL, OPEN, TODAY, LATE, WEEK, MAJOR, ACTIVE, DONE, CANCELLED, UNDATED }

/** P4-1d. Null/empty field = no restriction. [query] is matched against title and description. */
data class TaskFilter(
    val query: String = "",
    val topicId: TopicId? = null,
    val statuses: Set<TaskStatus> = emptySet(),
    val view: TaskView = TaskView.ALL,
)

/** One row. [isOverdue] is derived here once (due date before today, and the task is still open). */
data class TaskListItem(val task: Task, val isOverdue: Boolean)

private val TaskStatus.isOpen: Boolean get() = this == TaskStatus.TODO || this == TaskStatus.IN_PROGRESS

/**
 * Pure. Order: open tasks before completed/cancelled; among open ones overdue first, then higher priority, then
 * earlier due date (no due date last), then title. Completed/cancelled keep priority/title order only.
 */
fun buildTaskList(tasks: List<Task>, filter: TaskFilter, today: LocalDate): List<TaskListItem> {
    val q = filter.query.searchKey()
    val lastDay = CalendarDateEngine.plusDays(today, 6)
    return tasks.asSequence()
        .filter { filter.topicId == null || it.topicId == filter.topicId }
        .filter { filter.statuses.isEmpty() || it.status in filter.statuses }
        .filter { task ->
            val due = task.dueDate
            when (filter.view) {
                TaskView.ALL -> true
                TaskView.OPEN -> task.status.isOpen
                TaskView.TODAY -> task.status.isOpen && due == today
                TaskView.LATE -> task.status.isOpen && due != null && due < today
                TaskView.WEEK -> task.status.isOpen && due != null && due in today..lastDay
                TaskView.MAJOR -> task.status.isOpen && task.isMajorMission
                TaskView.ACTIVE -> task.status == TaskStatus.IN_PROGRESS
                TaskView.DONE -> task.isCompleted
                TaskView.CANCELLED -> task.status == TaskStatus.CANCELLED
                TaskView.UNDATED -> task.status.isOpen && due == null
            }
        }
        .filter { task -> q.isEmpty() || q in task.customCategory.orEmpty().searchKey() || q in task.title.searchKey() || q in task.description.searchKey() ||
            task.subtasks.any { q in it.title.searchKey() } }
        .map {
            val due = it.dueDate // local copy: a property of another module cannot be smart-cast
            TaskListItem(it, isOverdue = it.status.isOpen && due != null && due < today)
        }
        .sortedWith(
            compareBy<TaskListItem> { !it.task.status.isOpen }
                .thenBy { !it.isOverdue }
                .thenByDescending { it.task.priority.weight }
                .thenBy { it.task.dueDate == null }
                .thenBy { it.task.dueDate }
                .thenBy { it.task.title },
        )
        .toList()
}
