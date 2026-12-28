package com.lifeos.core.data.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.Subtask
import com.lifeos.core.domain.model.SubtaskId
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate

/**
 * Task header (table `tasks`). Enums are stored by name, dates as ISO. `completedOn` is kept because the domain
 * requires it iff status is COMPLETED. [topicId]/[linkedDebtId] are plain nullable columns WITHOUT foreign keys
 * for now: what happens to a task when its topic/debt is deleted is an open decision (not made in this step).
 */
@Entity(tableName = "tasks")
@kotlinx.serialization.Serializable
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val priority: String,
    val description: String,
    val status: String,
    val dueDate: String?,
    val topicId: String?,
    val linkedDebtId: String?,
    val isMajorMission: Boolean,
    val completedOn: String?,
    val boardIndex: Int? = null,
    val customCategory: String? = null,
)

/** Subtask row (table `task_subtasks`), deleted together with its task; [sortIndex] keeps list order. */
@Entity(
    tableName = "task_subtasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("taskId")],
)
@kotlinx.serialization.Serializable
data class SubtaskEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val sortIndex: Int,
    val title: String,
    val isCompleted: Boolean,
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id.value,
    title = title,
    category = category.name,
    priority = priority.name,
    description = description,
    status = status.name,
    dueDate = dueDate?.toString(),
    topicId = topicId?.value,
    linkedDebtId = linkedDebtId?.value,
    isMajorMission = isMajorMission,
    completedOn = completedOn?.toString(),
    boardIndex = boardIndex,
    customCategory = customCategory,
)

fun Task.toSubtaskEntities(): List<SubtaskEntity> = subtasks.mapIndexed { index, s ->
    SubtaskEntity(id = s.id.value, taskId = id.value, sortIndex = index, title = s.title, isCompleted = s.isCompleted)
}

fun SubtaskEntity.toDomain(): Subtask = Subtask(SubtaskId(id), title, isCompleted)

/** Rebuilds the task; [subtasks] may come in any order and are sorted by [SubtaskEntity.sortIndex]. */
fun TaskEntity.toDomain(subtasks: List<SubtaskEntity>): Task {
    require(subtasks.all { it.taskId == id }) { "Subtask row belongs to a different task" }
    return Task(
        id = TaskId(id),
        title = title,
        category = TaskCategory.valueOf(category),
        priority = TaskPriority.valueOf(priority),
        description = description,
        status = TaskStatus.valueOf(status),
        dueDate = dueDate?.let { LocalDate.parse(it) },
        topicId = topicId?.let { TopicId(it) },
        linkedDebtId = linkedDebtId?.let { DebtId(it) },
        subtasks = subtasks.sortedBy { it.sortIndex }.map { it.toDomain() },
        isMajorMission = isMajorMission,
        completedOn = completedOn?.let { LocalDate.parse(it) },
        boardIndex = boardIndex,
        customCategory = customCategory,
    )
}
