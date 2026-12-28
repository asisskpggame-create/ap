package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.SubtaskId
import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TaskId
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.TaskStatus
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class TaskFormTest {
    private val id = TaskId("t1")
    private fun input(title: String = "کار", subtasks: List<SubtaskDraft> = emptyList()) =
        TaskFormInput(title, TaskCategory.WORK, TaskPriority.HIGH, subtasks = subtasks)

    private fun valid(r: TaskFormResult) = (r as TaskFormResult.Valid).task
    private fun errors(r: TaskFormResult) = (r as TaskFormResult.Invalid).errors

    @Test fun blankTitleIsRequired() =
        assertEquals(mapOf(TaskField.TITLE to TaskFieldError.REQUIRED), errors(validateTaskForm(id, input("   "))))

    @Test fun blankSubtaskTitleIsAnError() {
        val r = validateTaskForm(id, input(subtasks = listOf(SubtaskDraft(SubtaskId("s1"), " "))))
        assertEquals(TaskFieldError.BLANK_SUBTASK, errors(r)[TaskField.SUBTASKS])
    }

    @Test fun duplicateSubtaskIdsAreAnError() {
        val s = SubtaskDraft(SubtaskId("s1"), "الف")
        assertEquals(TaskFieldError.DUPLICATE_SUBTASK_ID, errors(validateTaskForm(id, input(subtasks = listOf(s, s))))[TaskField.SUBTASKS])
    }

    @Test fun newTaskIsTodoTrimmedWithSubtasksInOrder() {
        val task = valid(validateTaskForm(id, input("  کار  ", listOf(SubtaskDraft(SubtaskId("s2"), "ب"), SubtaskDraft(SubtaskId("s1"), "الف", true)))))
        assertEquals("کار", task.title)
        assertEquals(TaskStatus.TODO, task.status)
        assertEquals(listOf("s2", "s1"), task.subtasks.map { it.id.value })
        assertEquals(1, task.completedSubtaskCount)
    }

    @Test fun linkedDebtIsStoredAsAPointerOnly() {
        val task = valid(validateTaskForm(id, input().copy(linkedDebtId = DebtId("d1"))))
        assertEquals(DebtId("d1"), task.linkedDebtId)
    }

    @Test fun editingKeepsStatusAndCompletionDate() {
        val done = Task(id, "قدیمی", TaskCategory.WORK, TaskPriority.LOW, status = TaskStatus.COMPLETED, completedOn = LocalDate(2026, 12, 1))
        val edited = valid(validateTaskForm(id, input("جدید"), existing = done))
        assertEquals("جدید", edited.title)
        assertEquals(TaskStatus.COMPLETED, edited.status)
        assertEquals(LocalDate(2026, 12, 1), edited.completedOn)
        assertIs<Task>(edited)
    }
}
