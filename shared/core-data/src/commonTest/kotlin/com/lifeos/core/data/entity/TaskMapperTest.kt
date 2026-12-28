package com.lifeos.core.data.entity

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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TaskMapperTest {
    private val d = LocalDate(2026, 12, 19)

    private fun roundTrip(t: Task) = t.toEntity().toDomain(t.toSubtaskEntities())

    private fun minimal() = Task(TaskId("t1"), "کار", TaskCategory.WORK, TaskPriority.MEDIUM)

    @Test
    fun roundTripFullTask() {
        val t = Task(
            TaskId("t1"), "پرداخت قسط", TaskCategory.FINANCE, TaskPriority.URGENT,
            description = "توضیح", status = TaskStatus.COMPLETED, dueDate = LocalDate(2027, 1, 1),
            topicId = TopicId("tp"), linkedDebtId = DebtId("d"),
            subtasks = listOf(Subtask(SubtaskId("s1"), "الف", true), Subtask(SubtaskId("s2"), "ب")),
            isMajorMission = true, completedOn = d,
        )
        assertEquals(t, roundTrip(t))
    }

    @Test
    fun roundTripMinimalKeepsNulls() {
        val t = minimal()
        val e = t.toEntity()
        assertNull(e.dueDate); assertNull(e.topicId); assertNull(e.linkedDebtId); assertNull(e.completedOn)
        assertTrue(t.toSubtaskEntities().isEmpty())
        assertEquals(t, roundTrip(t))
    }

    @Test
    fun subtaskOrderSurvivesShuffledRows() {
        val t = minimal().copy(subtasks = listOf("a", "b", "c").map { Subtask(SubtaskId(it), it) })
        assertEquals(t, t.toEntity().toDomain(t.toSubtaskEntities().reversed()))
    }

    @Test
    fun enumsStoredByName() {
        val e = minimal().copy(category = TaskCategory.STUDY, priority = TaskPriority.HIGH).toEntity()
        assertEquals("STUDY", e.category)
        assertEquals("HIGH", e.priority)
        assertEquals("TODO", e.status)
    }

    @Test
    fun corruptDataFailsLoudly() {
        val t = minimal().copy(subtasks = listOf(Subtask(SubtaskId("s"), "x")))
        val e = t.toEntity()
        val subs = t.toSubtaskEntities()
        assertFailsWith<IllegalArgumentException> { e.copy(priority = "NOW").toDomain(subs) }
        assertFailsWith<IllegalArgumentException> { e.copy(status = "COMPLETED").toDomain(subs) } // completedOn missing
        assertFailsWith<IllegalArgumentException> { e.toDomain(subs.map { it.copy(taskId = "other") }) }
    }
}
