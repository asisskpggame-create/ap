package com.lifeos.core.domain.planner

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import kotlinx.datetime.LocalDate

private const val MINUTE = 60_000L

/** One persisted cursor per series. A snooze replaces earlier alerts for that date only. */
data class EventAlarms(
    val event: CalendarEvent,
    val revision: String,
    val through: Long,
    val snoozes: Map<LocalDate, Long> = emptyMap(),
) {
    fun snooze(day: LocalDate, now: Long): EventAlarms {
        if (!event.occursOn(day) || event.leads.isEmpty() || now >= day.atTehran(event.end)) return this
        return copy(snoozes = snoozes + (day to (now + event.snoozeMinutes * MINUTE)))
    }

    fun nextTrigger(): Long? {
        var earliest = snoozes.values.minOrNull()
        for (lead in event.leads) {
            val delta = lead * MINUTE
            var from = Dates.today(through + delta)
            while (from <= event.lastDate) {
                val day = event.nextDate(from) ?: break
                val trigger = day.atTehran(event.start) - delta
                if (trigger > through && day !in snoozes) {
                    earliest = minOf(earliest ?: trigger, trigger)
                    break
                }
                from = Dates.plusDays(day, 1)
            }
        }
        return earliest
    }

    /** Collapse overdue leads into one notice per occurrence. Never replay an ended event on reboot. */
    fun poll(now: Long): AlarmBatch {
        val first = nextTrigger()
        if (first == null || first > now) return AlarmBatch(this, emptySet(), first)
        val due = mutableSetOf<LocalDate>()
        for ((day, at) in snoozes) {
            if (at <= now && now < maxOf(day.atTehran(event.end), at + 15 * MINUTE)) due += day
        }
        var day = maxOf(event.date, Dates.today(now))
        val limit = minOf(event.lastDate, Dates.today(now + (event.leads.maxOrNull() ?: 0) * MINUTE))
        while (day <= limit) {
            if (day !in snoozes && event.occursOn(day) && day.atTehran(event.end) > now) {
                val start = day.atTehran(event.start)
                if (event.leads.any { start - it * MINUTE in (through + 1)..now }) due += day
            }
            day = Dates.plusDays(day, 1)
        }
        val updated = copy(through = now, snoozes = snoozes.filterValues { it > now })
        return AlarmBatch(updated, due, updated.nextTrigger())
    }
}

data class AlarmBatch(val state: EventAlarms, val due: Set<LocalDate>, val next: Long?)
