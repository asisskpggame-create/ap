package com.lifeos.core.data.entity

import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId
import com.lifeos.core.domain.model.TaskCategory
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class HabitMapperTest {
    private val d = LocalDate(2026, 12, 19)

    @Test
    fun habitRoundTrip() {
        val h = Habit(HabitId("h1"), "مطالعه", d, TaskCategory.STUDY, isArchived = true)
        assertEquals(h, h.toEntity().toDomain())
    }

    @Test
    fun habitDefaultsRoundTrip() {
        val h = Habit(HabitId("h2"), "ورزش", d)
        assertEquals(TaskCategory.HEALTH, h.toEntity().toDomain().category)
        assertEquals("HEALTH", h.toEntity().category)
    }

    @Test
    fun checkInRoundTrip() {
        val c = HabitCheckIn(HabitId("h1"), d)
        val e = c.toEntity()
        assertEquals("2026-12-19", e.date)
        assertEquals("h1", e.habitId)
        assertEquals(c, e.toDomain())
    }

    @Test
    fun corruptRowsFailLoudly() {
        val e = Habit(HabitId("h"), "x", d).toEntity()
        assertFailsWith<IllegalArgumentException> { e.copy(category = "FUN").toDomain() }
        assertFailsWith<IllegalArgumentException> { e.copy(title = "").toDomain() }
        assertFailsWith<IllegalArgumentException> { HabitCheckInEntity("h", "not-a-date").toDomain() }
    }
}
