@file:OptIn(ExperimentalTime::class)

package com.lifeos.core.common.calendar

import com.lifeos.core.common.PersianDigits
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Pure Solar Hijri / Gregorian calendar engine (ported from old `CalendarDateEngine`).
 * Strict leap-year validation, explicit time zone AND explicit instant (no hidden clock/zone),
 * Iranian Saturday–Friday weeks, safe month/year navigation.
 *
 * Time-dependent functions take `epochMillis` (from a Clock owned by the caller) so tests are deterministic.
 */
object CalendarDateEngine {

    /** Resolved on access so a missing tz database never breaks object initialisation. */
    val DEFAULT_ZONE: TimeZone get() = TimeZone.of("Asia/Tehran")

    val WEEKDAY_SHORT_FA: List<String> = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    val GREGORIAN_MONTH_SHORT_EN: List<String> = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    )

    data class MonthGridCell(
        val jalaliDate: JalaliDate?,
        val gregorianDate: LocalDate?,
        val isToday: Boolean = false,
    )

    data class WeekRange(
        val startJalali: JalaliDate,
        val endJalali: JalaliDate,
        val startGregorian: LocalDate,
        val endGregorian: LocalDate,
        val days: List<Pair<JalaliDate, LocalDate>>,
    )

    fun plusDays(date: LocalDate, days: Int): LocalDate = date.plus(days, DateTimeUnit.DAY)

    fun normalizeDigits(input: String): String = PersianDigits.normalize(input)

    fun toPersianDigits(input: String): String = PersianDigits.toPersian(input)

    /**
     * Civil "today" in [zone] (default Asia/Tehran) for an instant given as UTC epoch millis (P4-2c). This is the ONLY
     * place the UI/ViewModels should build the `today` that habit streaks and task due dates take as a parameter.
     */
    fun today(epochMillis: Long, zone: TimeZone = DEFAULT_ZONE): LocalDate = localDate(zone, epochMillis)

    fun todayJalali(zone: TimeZone, epochMillis: Long): JalaliDate = fromGregorian(localDate(zone, epochMillis))

    fun fromGregorian(date: LocalDate): JalaliDate = JalaliDate.fromGregorian(date)

    fun toGregorianOrNull(date: JalaliDate): LocalDate? {
        if (date.month !in 1..12 || date.day !in 1..31) return null
        if (date.month in 7..12 && date.day > 30) return null
        val candidate = date.toGregorian() ?: return null
        return candidate.takeIf { fromGregorian(it) == date }
    }

    fun isLeapJalaliYear(year: Int): Boolean = toGregorianOrNull(JalaliDate(year, 12, 30)) != null

    fun monthLength(year: Int, month: Int): Int {
        require(month in 1..12) { "Month must be in 1..12, got $month" }
        return when {
            month <= 6 -> 31
            month <= 11 -> 30
            isLeapJalaliYear(year) -> 30
            else -> 29
        }
    }

    fun clampDayToMonth(year: Int, month: Int, day: Int): Int = day.coerceIn(1, monthLength(year, month))

    fun shiftMonth(year: Int, month: Int, selectedDay: Int, deltaMonths: Int): JalaliDate {
        val totalMonths = year * 12 + (month - 1) + deltaMonths
        val newYear = totalMonths.floorDiv(12)
        val newMonth = totalMonths.mod(12) + 1
        return JalaliDate(newYear, newMonth, clampDayToMonth(newYear, newMonth, selectedDay))
    }

    fun shiftYear(year: Int, month: Int, selectedDay: Int, deltaYears: Int): JalaliDate {
        val newYear = (year + deltaYears).coerceIn(MIN_YEAR, MAX_YEAR)
        return JalaliDate(newYear, month, clampDayToMonth(newYear, month, selectedDay))
    }

    /** Strict parse of `YYYY/MM/DD` or `YYYY-MM-DD` (Persian/Arabic digits ok); rejects e.g. 1404/12/30. */
    fun parseStrict(raw: String): JalaliDate? {
        val normalized = normalizeDigits(raw).trim()
        if (normalized.isEmpty()) return null
        val match = STRICT_DATE.find(normalized) ?: return null
        val year = match.groupValues[1].toIntOrNull() ?: return null
        val month = match.groupValues[2].toIntOrNull() ?: return null
        val day = match.groupValues[3].toIntOrNull() ?: return null
        if (year !in MIN_YEAR..MAX_YEAR || month !in 1..12) return null
        if (day !in 1..monthLength(year, month)) return null
        return JalaliDate(year, month, day).takeIf { toGregorianOrNull(it) != null }
    }

    /** Explicit Solar Hijri dates plus relative markers (امروز، فردا، پس‌فردا، دیروز) in the given zone/instant. */
    fun parseTaskDate(rawDueDate: String, zone: TimeZone, epochMillis: Long): JalaliDate? {
        val trimmed = rawDueDate.trim()
        if (trimmed.isEmpty()) return null
        parseStrict(trimmed)?.let { return it }
        val base = localDate(zone, epochMillis)
        return when {
            trimmed.startsWith("امروز") -> fromGregorian(base)
            trimmed.startsWith("فردا") -> fromGregorian(plusDays(base, 1))
            trimmed.startsWith("پس‌فردا") || trimmed.startsWith("پس فردا") -> fromGregorian(plusDays(base, 2))
            trimmed.startsWith("دیروز") -> fromGregorian(base.minus(1, DateTimeUnit.DAY))
            else -> null
        }
    }

    /** Iranian week index: Saturday=0 .. Friday=6. */
    fun iranianWeekdayIndex(dayOfWeek: DayOfWeek): Int = (dayOfWeek.isoDayNumber + 1) % 7

    /** Saturday–Friday week containing [anchorDate]. */
    fun iranianWeekRange(anchorDate: JalaliDate): WeekRange {
        val anchorGregorian = toGregorianOrNull(anchorDate) ?: error("Invalid Jalali date: $anchorDate")
        val startGreg = anchorGregorian.minus(iranianWeekdayIndex(anchorGregorian.dayOfWeek), DateTimeUnit.DAY)
        val days = (0..6).map { idx ->
            val greg = plusDays(startGreg, idx)
            fromGregorian(greg) to greg
        }
        return WeekRange(days.first().first, days.last().first, days.first().second, days.last().second, days)
    }

    /** Saturday–Friday month grid (always a multiple of 7 cells) with paired Gregorian dates. */
    fun buildMonthGrid(year: Int, month: Int, today: JalaliDate): List<MonthGridCell> {
        val firstGreg = toGregorianOrNull(JalaliDate(year, month, 1)) ?: return emptyList()
        val leadingEmpty = iranianWeekdayIndex(firstGreg.dayOfWeek)
        val daysInMonth = monthLength(year, month)
        val cells = ArrayList<MonthGridCell>(leadingEmpty + daysInMonth + 6)
        repeat(leadingEmpty) { cells.add(MonthGridCell(null, null)) }
        for (day in 1..daysInMonth) {
            val j = JalaliDate(year, month, day)
            cells.add(MonthGridCell(j, plusDays(firstGreg, day - 1), isToday = j == today))
        }
        while (cells.size % 7 != 0) cells.add(MonthGridCell(null, null))
        return cells
    }

    /** Compact Gregorian range label spanning the given Jalali month. */
    fun gregorianSpanLabel(year: Int, month: Int): String {
        val first = toGregorianOrNull(JalaliDate(year, month, 1)) ?: return ""
        val last = plusDays(first, monthLength(year, month) - 1)
        val firstM = GREGORIAN_MONTH_SHORT_EN[first.month.ordinal]
        val lastM = GREGORIAN_MONTH_SHORT_EN[last.month.ordinal]
        return when {
            first.year != last.year -> "$firstM ${first.year}–$lastM ${last.year}"
            firstM == lastM -> "$firstM ${first.year}"
            else -> "$firstM–$lastM ${first.year}"
        }
    }

    fun formatGregorianShort(date: LocalDate): String =
        "${date.day} ${GREGORIAN_MONTH_SHORT_EN[date.month.ordinal]} ${date.year}"

    const val MIN_YEAR = 1200
    private const val MAX_YEAR = 1600
    private val STRICT_DATE = Regex("""^(\d{4})[/-](\d{1,2})[/-](\d{1,2})(?:\D|$)""")

    private fun localDate(zone: TimeZone, epochMillis: Long): LocalDate =
        Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone).date
}
