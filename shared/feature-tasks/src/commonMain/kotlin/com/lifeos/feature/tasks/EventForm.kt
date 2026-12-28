package com.lifeos.feature.tasks

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.planner.*
import kotlinx.datetime.LocalDate

enum class EventError { TITLE, NOTES, DATE, TIME, REPEAT, UNTIL, ALERT, SNOOZE }

sealed interface EventCheck {
    data class Invalid(val error: EventError) : EventCheck
    data class Ready(val event: CalendarEvent, val conflict: LocalDate?) : EventCheck
}

private val numericDate = Regex("""[0-9]{4}[-/][0-9]{1,2}[-/][0-9]{1,2}""")

internal fun dateField(raw: String): LocalDate? {
    val text = Dates.normalizeDigits(raw.trim())
    if (!numericDate.matches(text)) return null
    return Dates.parseStrict(text)?.toGregorian()?.takeIf { it <= plannerEnd }
}

private fun String.number() = Dates.normalizeDigits(trim()).takeIf { s -> s.all { it in '0'..'9' } }?.toIntOrNull()

data class EventForm(
    val id: String,
    val day: String,
    val start: String,
    val end: String,
    val title: String = "",
    val notes: String = "",
    val frequency: Frequency = Frequency.ONCE,
    val interval: String = "۱",
    val weekdays: Set<Int> = emptySet(),
    val until: String = "",
    val leads: Set<Int> = emptySet(),
    val snooze: String = "۱۰",
    val customLead: String = "",
    val original: CalendarEvent? = null,
    val occurrence: LocalDate? = null,
) {
    companion object {
        fun create(id: String, date: LocalDate, hour: Int) = EventForm(id, Dates.fromGregorian(date).persian(),
            clockLabel(hour * 60), clockLabel((hour + 1) * 60), weekdays = setOf(date.weekIndex()))

        fun edit(event: CalendarEvent, occurrence: LocalDate? = null, id: String = event.id) = EventForm(
            id, Dates.fromGregorian(occurrence ?: event.date).persian(), clockLabel(event.start),
            clockLabel(event.end), event.title, event.notes,
            if (occurrence == null) event.frequency else Frequency.ONCE,
            Dates.toPersianDigits(event.interval.toString()),
            event.weekdays.ifEmpty { setOf(event.date.weekIndex()) },
            event.until?.let { Dates.fromGregorian(it).persian() }.orEmpty(), event.leads,
            Dates.toPersianDigits(event.snoozeMinutes.toString()), original = event, occurrence = occurrence,
        )
    }

    fun check(others: List<CalendarEvent>): EventCheck {
        if (title.isBlank() || title.length > 160) return EventCheck.Invalid(EventError.TITLE)
        if (notes.length > 4000) return EventCheck.Invalid(EventError.NOTES)
        val date = dateField(day) ?: return EventCheck.Invalid(EventError.DATE)
        val from = parseClock(start)
        val to = parseClock(end)
        if (from == null || to == null || from >= to) return EventCheck.Invalid(EventError.TIME)
        val repeats = frequency != Frequency.ONCE
        val step = if (repeats) interval.number() else 1
        val days = if (frequency == Frequency.WEEKLY) weekdays else emptySet()
        if (step == null || step !in 1..99 || frequency == Frequency.WEEKLY && days.isEmpty()) {
            return EventCheck.Invalid(EventError.REPEAT)
        }
        val cutoff = if (repeats && until.isNotBlank()) {
            dateField(until)?.takeIf { it >= date } ?: return EventCheck.Invalid(EventError.UNTIL)
        } else null
        val alerts = if (customLead.isBlank()) leads else {
            val minutes = customLead.number()?.takeIf { it in 1..10080 } ?: return EventCheck.Invalid(EventError.ALERT)
            leads + minutes
        }
        if (alerts.size > 8) return EventCheck.Invalid(EventError.ALERT)
        val delay = if (alerts.isEmpty()) 10 else snooze.number()
        if (delay == null || delay !in 1..1440) return EventCheck.Invalid(EventError.SNOOZE)
        val skipped = if (repeats) original?.excluded.orEmpty() else emptySet()
        val event = CalendarEvent(id, title.trim(), date, from, to, notes.trim(), frequency,
            step, days, cutoff, alerts, delay, skipped)
        val first = event.nextDate(date) ?: return EventCheck.Invalid(EventError.UNTIL)
        val candidates = others.filter { it.id != id && event.overlaps(it) &&
            it.date <= event.lastDate && it.lastDate >= first }
        if (candidates.isNotEmpty()) {
            var day = first
            while (day <= event.lastDate) {
                if (event.occursOn(day) && candidates.any {
                    !(day == occurrence && it.id == original?.id) && it.occursOn(day)
                }) return EventCheck.Ready(event, day)
                day = Dates.plusDays(day, 1)
            }
        }
        return EventCheck.Ready(event, null)
    }
}
