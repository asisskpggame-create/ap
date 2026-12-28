package com.lifeos.core.domain.reminder

import kotlin.test.Test
import kotlin.test.assertEquals

class ReminderRetryTest {
    @Test
    fun delayDoublesAndStopsAtFifteenMinutes() {
        assertEquals(listOf(1L, 2L, 4L, 8L, 15L, 15L), (0..5).map { retryDelayMillis(it) / 60_000L })
        assertEquals(15L * 60_000L, retryDelayMillis(Int.MAX_VALUE))
    }
}
