package com.lifeos.core.domain.finance

import com.lifeos.core.common.calendar.CalendarDateEngine
import com.lifeos.core.common.calendar.JalaliDate

/**
 * Inclusive Gregorian [DateRange] of one Jalali month, so monthly reports never mix months (ROADMAP P3-4).
 * Returns null for a month outside 1..12 or a year the calendar engine cannot convert.
 */
fun jalaliMonthRange(year: Int, month: Int): DateRange? {
    if (month !in 1..12) return null
    val start = CalendarDateEngine.toGregorianOrNull(JalaliDate(year, month, 1)) ?: return null
    val lastDay = CalendarDateEngine.monthLength(year, month)
    val end = CalendarDateEngine.toGregorianOrNull(JalaliDate(year, month, lastDay)) ?: return null
    return DateRange(start, end)
}
