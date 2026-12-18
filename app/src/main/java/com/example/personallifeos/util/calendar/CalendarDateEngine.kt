package com.example.personallifeos.util.calendar

import com.example.personallifeos.util.JalaliDate
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

/**
 * Pure, side-effect-free Solar Hijri (Iranian) / Gregorian calendar engine for CAL-01.
 * Keeps PersianUtils and JalaliDate untouched while enforcing strict leap-year validation,
 * timezone-explicit "today" lookup, Iranian Saturday–Friday week ranges, and safe navigation.
 */
object CalendarDateEngine {

    val DEFAULT_ZONE: ZoneId = ZoneId.of("Asia/Tehran")

    val WEEKDAY_SHORT_FA = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    val GREGORIAN_MONTH_SHORT_EN = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    data class MonthGridCell(
        val jalaliDate: JalaliDate?,
        val gregorianDate: LocalDate?,
        val isToday: Boolean = false
    )

    data class WeekRange(
        val startJalali: JalaliDate,
        val endJalali: JalaliDate,
        val startGregorian: LocalDate,
        val endGregorian: LocalDate,
        val days: List<Pair<JalaliDate, LocalDate>>
    )

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(
                when (ch) {
                    in '۰'..'۹' -> ('0' + (ch - '۰'))
                    in '٠'..'٩' -> ('0' + (ch - '٠'))
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(if (ch in '0'..'9') ('۰' + (ch - '0')) else ch)
        }
        return sb.toString()
    }

    fun todayJalali(
        zoneId: ZoneId = ZoneId.systemDefault(),
        instant: Instant = Instant.now()
    ): JalaliDate {
        val localDate = instant.atZone(zoneId).toLocalDate()
        return fromGregorian(localDate)
    }

    fun fromGregorian(date: LocalDate): JalaliDate {
        return JalaliDate.fromGregorian(date)
    }

    fun toGregorianOrNull(date: JalaliDate): LocalDate? {
        if (date.month !in 1..12 || date.day !in 1..31) return null
        if (date.month in 7..11 && date.day > 30) return null
        if (date.month == 12 && date.day > 30) return null
        val candidate = date.toGregorian() ?: return null
        return candidate.takeIf { fromGregorian(it) == date }
    }

    fun isLeapJalaliYear(year: Int): Boolean {
        return toGregorianOrNull(JalaliDate(year, 12, 30)) != null
    }

    fun monthLength(year: Int, month: Int): Int {
        require(month in 1..12) { "Month must be in 1..12, got $month" }
        return when {
            month <= 6 -> 31
            month <= 11 -> 30
            isLeapJalaliYear(year) -> 30
            else -> 29
        }
    }

    fun clampDayToMonth(year: Int, month: Int, day: Int): Int {
        val maxDay = monthLength(year, month)
        return day.coerceIn(1, maxDay)
    }

    fun shiftMonth(year: Int, month: Int, selectedDay: Int, deltaMonths: Int): JalaliDate {
        val totalMonths = year * 12 + (month - 1) + deltaMonths
        val newYear = Math.floorDiv(totalMonths, 12)
        val newMonth = Math.floorMod(totalMonths, 12) + 1
        val clampedDay = clampDayToMonth(newYear, newMonth, selectedDay)
        return JalaliDate(newYear, newMonth, clampedDay)
    }

    fun shiftYear(year: Int, month: Int, selectedDay: Int, deltaYears: Int): JalaliDate {
        val newYear = (year + deltaYears).coerceIn(1200, 1600)
        val clampedDay = clampDayToMonth(newYear, month, selectedDay)
        return JalaliDate(newYear, month, clampedDay)
    }

    /**
     * Strictly parses a Solar Hijri date (YYYY/MM/DD or YYYY-MM-DD), rejecting invalid
     * days such as Esfand 30 in a non-leap year (e.g. 1404/12/30).
     */
    fun parseStrict(raw: String): JalaliDate? {
        val normalized = normalizeDigits(raw).trim()
        if (normalized.isEmpty()) return null
        val match = Regex("""^(\d{4})[/-](\d{1,2})[/-](\d{1,2})(?:\D|$)""").find(normalized)
            ?: return null
        val year = match.groupValues[1].toIntOrNull() ?: return null
        val month = match.groupValues[2].toIntOrNull() ?: return null
        val day = match.groupValues[3].toIntOrNull() ?: return null
        if (year !in 1200..1600 || month !in 1..12) return null
        if (day !in 1..monthLength(year, month)) return null
        val candidate = JalaliDate(year, month, day)
        return candidate.takeIf { toGregorianOrNull(it) != null }
    }

    /**
     * Parses a task due date string safely. Handles explicit Solar Hijri dates and
     * common Persian relative markers ("امروز", "فردا", "پس‌فردا") using the given zone/clock.
     */
    fun parseTaskDate(
        rawDueDate: String,
        zoneId: ZoneId = ZoneId.systemDefault(),
        instant: Instant = Instant.now()
    ): JalaliDate? {
        val trimmed = rawDueDate.trim()
        if (trimmed.isEmpty()) return null
        parseStrict(trimmed)?.let { return it }
        val base = instant.atZone(zoneId).toLocalDate()
        return when {
            trimmed.startsWith("امروز") -> fromGregorian(base)
            trimmed.startsWith("فردا") -> fromGregorian(base.plusDays(1))
            trimmed.startsWith("پس‌فردا") || trimmed.startsWith("پس فردا") -> fromGregorian(base.plusDays(2))
            trimmed.startsWith("دیروز") -> fromGregorian(base.minusDays(1))
            else -> null
        }
    }

    /** Maps java.time.DayOfWeek to Iranian week index: Saturday=0 .. Friday=6. */
    fun iranianWeekdayIndex(dayOfWeek: DayOfWeek): Int = (dayOfWeek.value + 1) % 7

    /** Computes the Saturday–Friday Iranian week containing [anchorDate]. */
    fun iranianWeekRange(anchorDate: JalaliDate): WeekRange {
        val anchorGregorian = toGregorianOrNull(anchorDate)
            ?: error("Invalid Jalali date: $anchorDate")
        val offsetFromSaturday = iranianWeekdayIndex(anchorGregorian.dayOfWeek).toLong()
        val startGreg = anchorGregorian.minusDays(offsetFromSaturday)
        val days = (0L..6L).map { idx ->
            val greg = startGreg.plusDays(idx)
            fromGregorian(greg) to greg
        }
        return WeekRange(
            startJalali = days.first().first,
            endJalali = days.last().first,
            startGregorian = days.first().second,
            endGregorian = days.last().second,
            days = days
        )
    }

    /**
     * Generates a complete Saturday–Friday month grid (always multiples of 7 cells)
     * with paired Gregorian dates for dual-calendar rendering.
     */
    fun buildMonthGrid(
        year: Int,
        month: Int,
        today: JalaliDate
    ): List<MonthGridCell> {
        val firstJalali = JalaliDate(year, month, 1)
        val firstGreg = toGregorianOrNull(firstJalali) ?: return emptyList()
        val leadingEmpty = iranianWeekdayIndex(firstGreg.dayOfWeek)
        val daysInMonth = monthLength(year, month)

        val cells = ArrayList<MonthGridCell>(leadingEmpty + daysInMonth + 6)
        repeat(leadingEmpty) {
            cells.add(MonthGridCell(jalaliDate = null, gregorianDate = null))
        }
        for (day in 1..daysInMonth) {
            val j = JalaliDate(year, month, day)
            val g = firstGreg.plusDays((day - 1).toLong())
            cells.add(MonthGridCell(jalaliDate = j, gregorianDate = g, isToday = j == today))
        }
        while (cells.size % 7 != 0) {
            cells.add(MonthGridCell(jalaliDate = null, gregorianDate = null))
        }
        return cells
    }

    /** Returns a compact Gregorian month/year range label spanning the given Jalali month. */
    fun gregorianSpanLabel(year: Int, month: Int): String {
        val first = toGregorianOrNull(JalaliDate(year, month, 1)) ?: return ""
        val last = first.plusDays((monthLength(year, month) - 1).toLong())
        val firstM = GREGORIAN_MONTH_SHORT_EN[first.monthValue - 1]
        val lastM = GREGORIAN_MONTH_SHORT_EN[last.monthValue - 1]
        return if (first.year == last.year) {
            if (firstM == lastM) "$firstM ${first.year}" else "$firstM–$lastM ${first.year}"
        } else {
            "$firstM ${first.year}–$lastM ${last.year}"
        }
    }

    fun formatGregorianShort(date: LocalDate): String {
        val monthName = GREGORIAN_MONTH_SHORT_EN[date.monthValue - 1]
        return String.format(Locale.ROOT, "%d %s %d", date.dayOfMonth, monthName, date.year)
    }
}
