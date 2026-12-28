@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.lifeos.core.domain.planner

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.common.calendar.IranCalendar
import com.lifeos.core.common.calendar.JalaliDate
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.toInstant

enum class Frequency { ONCE, DAILY, WEEKLY, MONTHLY, YEARLY }

val plannerEnd: LocalDate by lazy {
    val year = IranCalendar.LAST_PLANNER_YEAR
    requireNotNull(JalaliDate(year, 12, Dates.monthLength(year, 12)).toGregorian())
}

fun LocalDate.weekIndex() = Dates.iranianWeekdayIndex(dayOfWeek)

fun LocalDate.atTehran(minute: Int): Long {
    if (minute == 1440) return Dates.plusDays(this, 1).atTehran(0)
    return LocalDateTime(this, LocalTime(minute / 60, minute % 60))
        .toInstant(Dates.DEFAULT_ZONE).toEpochMilliseconds()
}

fun parseClock(input: String): Int? {
    val parts = Dates.normalizeDigits(input.trim()).split(':')
    if (parts.size != 2 || parts[0].length !in 1..2 || parts[1].length != 2 ||
        parts.any { part -> part.any { it !in '0'..'9' } }) return null
    val h = parts[0].toInt()
    val m = parts[1].toInt()
    if (h > 24 || m > 59 || h == 24 && m != 0) return null
    return h * 60 + m
}

fun clockLabel(minute: Int): String = Dates.toPersianDigits(
    (minute / 60).toString().padStart(2, '0') + ":" + (minute % 60).toString().padStart(2, '0'),
)

data class CalendarEvent(
    val id: String,
    val title: String,
    val date: LocalDate,
    val start: Int,
    val end: Int,
    val notes: String = "",
    val frequency: Frequency = Frequency.ONCE,
    val interval: Int = 1,
    val weekdays: Set<Int> = emptySet(),
    val until: LocalDate? = null,
    val leads: Set<Int> = emptySet(),
    val snoozeMinutes: Int = 10,
    val excluded: Set<LocalDate> = emptySet(),
) {
    init {
        require(id.isNotBlank() && title.isNotBlank() && title.length <= 160 && notes.length <= 4000)
        require(start in 0..1439 && end in (start + 1)..1440)
        require(date <= plannerEnd && Dates.fromGregorian(date).year >= Dates.MIN_YEAR)
        require(interval in 1..99 && (until == null || until in date..plannerEnd))
        require(weekdays.all { it in 0..6 } && (frequency != Frequency.WEEKLY || weekdays.isNotEmpty()))
        require(leads.size <= 8 && leads.all { it in 0..10080 } && snoozeMinutes in 1..1440)
    }

    private val anchor = Dates.fromGregorian(date)
    val lastDate get() = if (frequency == Frequency.ONCE) date else until ?: plannerEnd

    fun occursOn(day: LocalDate): Boolean {
        if (day < date || day > lastDate || day in excluded) return false
        val elapsed = day.toEpochDays() - date.toEpochDays()
        return when (frequency) {
            Frequency.ONCE -> day == date
            Frequency.DAILY -> elapsed.toInt() % interval == 0
            Frequency.WEEKLY -> day.weekIndex() in weekdays &&
                ((elapsed.toInt() + date.weekIndex()) / 7) % interval == 0
            Frequency.MONTHLY, Frequency.YEARLY -> {
                // Always use the original day, even after a shorter Esfand.
                val j = Dates.fromGregorian(day)
                val months = (j.year - anchor.year) * 12 + j.month - anchor.month
                val step = if (frequency == Frequency.YEARLY) interval * 12 else interval
                // A shorter month matches only on its last day. Avoid a leap-year
                // conversion for every visible cell and every alarm lead in Esfand.
                months % step == 0 && (j.day == anchor.day ||
                    (j.day in 29 until anchor.day && Dates.fromGregorian(Dates.plusDays(day, 1)).day == 1))
            }
        }
    }

    fun nextDate(from: LocalDate): LocalDate? {
        var day = maxOf(from, date)
        while (day <= lastDate) {
            if (occursOn(day)) return day
            day = Dates.plusDays(day, 1)
        }
        return null
    }

    fun overlaps(other: CalendarEvent) = start < other.end && other.start < end
}

fun List<CalendarEvent>.onDay(day: LocalDate) = filter { it.occursOn(day) }
    .sortedWith(compareBy(CalendarEvent::start, CalendarEvent::end, CalendarEvent::title))
