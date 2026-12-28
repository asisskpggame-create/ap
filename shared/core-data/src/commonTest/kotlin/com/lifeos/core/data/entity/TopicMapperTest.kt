package com.lifeos.core.data.entity

import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class TopicMapperTest {
    private val start = LocalDate(2026, 12, 19)

    @Test
    fun roundTripFull() {
        val t = Topic(
            TopicId("tp1"), "یادگیری کاتلین", start, "توضیح", "مطالعه", TaskPriority.HIGH,
            LocalDate(2027, 3, 1), isArchived = true, colorArgb = 0xFF336699L, iconKey = "book",
        )
        assertEquals(t, t.toEntity().toDomain())
    }

    @Test
    fun roundTripMinimalKeepsNulls() {
        val t = Topic(TopicId("tp2"), "ساده", start)
        val e = t.toEntity()
        assertNull(e.tag); assertNull(e.endDate); assertNull(e.colorArgb); assertNull(e.iconKey)
        assertEquals(t, e.toDomain())
    }

    @Test
    fun largeArgbSurvivesAsLong() {
        val t = Topic(TopicId("tp3"), "رنگ", start, colorArgb = 0xFFFFFFFFL)
        assertEquals(0xFFFFFFFFL, t.toEntity().toDomain().colorArgb)
    }

    @Test
    fun priorityStoredByName() = assertEquals("MEDIUM", Topic(TopicId("tp4"), "x", start).toEntity().priority)

    @Test
    fun corruptRowsFailLoudly() {
        val e = Topic(TopicId("tp5"), "x", start).toEntity()
        assertFailsWith<IllegalArgumentException> { e.copy(priority = "ASAP").toDomain() }
        assertFailsWith<IllegalArgumentException> { e.copy(endDate = "2026-01-01").toDomain() }
        assertFailsWith<IllegalArgumentException> { e.copy(title = " ").toDomain() }
    }
}
