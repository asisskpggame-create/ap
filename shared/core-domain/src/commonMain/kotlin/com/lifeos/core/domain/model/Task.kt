package com.lifeos.core.domain.model

import kotlinx.datetime.LocalDate

enum class TaskCategory { WORK, PERSONAL, FINANCE, HEALTH, STUDY, GROWTH }

/** [weight] is the sort order (higher = more urgent). */
enum class TaskPriority(val weight: Int) { LOW(1), MEDIUM(2), HIGH(3), URGENT(4) }

enum class TaskStatus { TODO, IN_PROGRESS, COMPLETED, CANCELLED }

data class Subtask(
    val id: SubtaskId,
    val title: String,
    val isCompleted: Boolean = false,
) {
    init { requireNotBlank(title, "Subtask title") }
}

/**
 * A task. [status] is the single source of truth (the old project also kept a `completed` boolean that could
 * disagree). [completedOn] is set if and only if status is COMPLETED. Reminders are separate ([Reminder]).
 * Links are typed ids, so a task never owns a second copy of a debt/topic record (ROADMAP P4-4).
 */
data class Task(
    val id: TaskId,
    val title: String,
    val category: TaskCategory,
    val priority: TaskPriority,
    val description: String = "",
    val status: TaskStatus = TaskStatus.TODO,
    val dueDate: LocalDate? = null,
    val topicId: TopicId? = null,
    val linkedDebtId: DebtId? = null,
    val subtasks: List<Subtask> = emptyList(),
    val isMajorMission: Boolean = false,
    val completedOn: LocalDate? = null,
    val boardIndex: Int? = null,
    val customCategory: String? = null,
) {
    val isCompleted: Boolean get() = status == TaskStatus.COMPLETED
    val completedSubtaskCount: Int get() = subtasks.count { it.isCompleted }

    init {
        requireNotBlank(title, "Task title")
        require(customCategory == null || (customCategory.isNotBlank() && customCategory.length <= 48))
        require((status == TaskStatus.COMPLETED) == (completedOn != null)) { "completedOn must be set iff status is COMPLETED" }
        require(subtasks.map { it.id }.toSet().size == subtasks.size) { "Duplicate subtask ids" }
    }
}
