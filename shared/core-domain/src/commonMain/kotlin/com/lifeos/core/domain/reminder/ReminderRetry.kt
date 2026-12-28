package com.lifeos.core.domain.reminder

/** Delay before retrying a failed reschedule: 1, 2, 4, 8 minutes, then 15 minutes at most. */
fun retryDelayMillis(previousFailures: Int): Long =
    minOf(1L shl previousFailures.coerceIn(0, 4), 15L) * 60_000L
