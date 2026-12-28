package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.Subtask
import com.lifeos.core.domain.model.SubtaskId
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate

/** A subtask as typed in the form. [id] is supplied by the caller when the row is added (the domain makes no ids). */
data class SubtaskDraft(val id: SubtaskId, val title: String, val isCompleted: Boolean = false)

/**
 * P4-1e + P4-4a (state only). [linkedDebtId] only POINTS at a debt; saving or completing a task never creates a
 * payment (ROADMAP P4-4, tested in TaskDebtLinkTest).
 */
data class TaskFormInput(
    val title: String,
    val category: TaskCategory,
    val priority: TaskPriority,
    val description: String = "",
    val dueDate: LocalDate? = null,
    val topicId: TopicId? = null,
    val linkedDebtId: DebtId? = null,
    val isMajorMission: Boolean = false,
    val subtasks: List<SubtaskDraft> = emptyList(),
    val customCategory: String? = null,
)

enum class TaskField { TITLE, SUBTASKS }
enum class TaskFieldError { REQUIRED, DUPLICATE_SUBTASK_ID, BLANK_SUBTASK }

sealed interface TaskFormResult {
    data class Valid(val task: Task) : TaskFormResult
    data class Invalid(val errors: Map<TaskField, TaskFieldError>) : TaskFormResult
}

/**
 * Pure. Titles are trimmed. A blank subtask title is an error (not silently dropped, the user sees which row is
 * empty); duplicate subtask ids are an error. When [existing] is given, its `id`, `status` and `completedOn` are
 * kept: editing the form never completes or reopens a task (that is [com.lifeos.core.domain.task.TaskCompletion]).
 */
fun validateTaskForm(id: TaskId, input: TaskFormInput, existing: Task? = null): TaskFormResult {
    val errors = linkedMapOf<TaskField, TaskFieldError>()
    if (input.title.isBlank()) errors[TaskField.TITLE] = TaskFieldError.REQUIRED
    if (input.subtasks.any { it.title.isBlank() }) errors[TaskField.SUBTASKS] = TaskFieldError.BLANK_SUBTASK
    else if (input.subtasks.map { it.id }.toSet().size != input.subtasks.size) errors[TaskField.SUBTASKS] = TaskFieldError.DUPLICATE_SUBTASK_ID
    if (errors.isNotEmpty()) return TaskFormResult.Invalid(errors)

    val base = existing ?: Task(id, input.title.trim(), input.category, input.priority)
    return TaskFormResult.Valid(
        base.copy(
            id = existing?.id ?: id,
            title = input.title.trim(),
            category = input.category,
            customCategory = input.customCategory?.trim()?.takeIf { it.isNotBlank() },
            priority = input.priority,
            description = input.description.trim(),
            dueDate = input.dueDate,
            topicId = input.topicId,
            linkedDebtId = input.linkedDebtId,
            isMajorMission = input.isMajorMission,
            subtasks = input.subtasks.map { Subtask(it.id, it.title.trim(), it.isCompleted) },
        ),
    )
}
