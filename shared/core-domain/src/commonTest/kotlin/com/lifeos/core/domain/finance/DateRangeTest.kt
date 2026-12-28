package com.lifeos.core.domain.finance

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DateRangeTest {
    private val range = DateRange(LocalDate(2026, 12, 1), LocalDate(2026, 12, 31))

    @Test
    fun boundariesAreInclusive() {
        assertTrue(LocalDate(2026, 12, 1) in range)
        assertTrue(LocalDate(2026, 12, 31) in range)
    }

    @Test
    fun outsideDatesAreExcluded() {
        assertFalse(LocalDate(2026, 11, 30) in range)
        assertFalse(LocalDate(2027, 1, 1) in range)
    }

    @Test
    fun singleDayRangeIsValid() {
        val day = LocalDate(2026, 12, 19)
        assertTrue(day in DateRange(day, day))
    }

    @Test
    fun endBeforeStartIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            DateRange(LocalDate(2026, 12, 2), LocalDate(2026, 12, 1))
        }
    }
}
