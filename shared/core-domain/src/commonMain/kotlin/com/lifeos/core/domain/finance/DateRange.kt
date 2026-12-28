package com.lifeos.core.domain.finance

import kotlinx.datetime.LocalDate

/** Inclusive civil-date range [start]..[end]. Jalali month bounds are built on top of this in P3-4. */
data class DateRange(val start: LocalDate, val end: LocalDate) {
    init { require(end >= start) { "DateRange end must not be before start" } }

    operator fun contains(date: LocalDate): Boolean = date >= start && date <= end
}
