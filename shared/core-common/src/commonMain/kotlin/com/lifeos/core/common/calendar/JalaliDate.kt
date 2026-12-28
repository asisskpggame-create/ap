package com.lifeos.core.common.calendar

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * Date-only Solar Hijri value (33-year arithmetic cycle, same algorithm as the old project).
 * Pure commonMain: no java.*; "today"/zone logic lives in [CalendarDateEngine].
 *
 * Intentionally NOT ported from the old class (see docs/PROGRESS.md P0-4):
 * `parse` (duplicate of [CalendarDateEngine.parseStrict]), `nextMonth` (duplicate of
 * [CalendarDateEngine.shiftMonth], wrong for negative deltas), and the clock/reminder helpers
 * (`today`, `daysFromNow`, `isBeforeToday`, `reminderEpoch`) which belong to P4-3.
 */
data class JalaliDate(val year: Int, val month: Int, val day: Int) {

    fun ascii(): String = "${year.toString().padStart(4, '0')}/${month.toString().padStart(2, '0')}/${day.toString().padStart(2, '0')}"

    fun persian(): String = CalendarDateEngine.toPersianDigits(ascii())

    /** Gregorian date for this Jalali date, or null if the date does not exist (e.g. 1404/12/30). */
    fun toGregorian(): LocalDate? {
        var date = LocalDate(year + 621, 3, 19)
        repeat(SEARCH_DAYS) {
            if (fromGregorian(date) == this) return date
            date = date.plus(1, DateTimeUnit.DAY)
        }
        return null
    }

    fun monthLength(): Int = when {
        month <= 6 -> 31
        month < 12 -> 30
        copy(day = 30).toGregorian() != null -> 30
        else -> 29
    }

    companion object {
        private const val SEARCH_DAYS = 370
        private val DAYS_BEFORE_GREGORIAN_MONTH = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)

        fun fromGregorian(date: LocalDate): JalaliDate {
            var gy = date.year
            val gm = date.month.ordinal + 1
            val gd = date.day
            val jyBase: Int
            if (gy > 1600) {
                jyBase = 979
                gy -= 1600
            } else {
                jyBase = 0
                gy -= 621
            }
            val gy2 = if (gm > 2) gy + 1 else gy
            var days = 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 - 80 + gd +
                DAYS_BEFORE_GREGORIAN_MONTH[gm - 1]
            var jy = jyBase + 33 * (days / 12053)
            days %= 12053
            jy += 4 * (days / 1461)
            days %= 1461
            if (days > 365) {
                jy += (days - 1) / 365
                days = (days - 1) % 365
            }
            return if (days < 186) {
                JalaliDate(jy, 1 + days / 31, 1 + days % 31)
            } else {
                JalaliDate(jy, 7 + (days - 186) / 30, 1 + (days - 186) % 30)
            }
        }
    }
}
