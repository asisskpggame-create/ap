package com.lifeos.feature.tasks

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.planner.*
import kotlin.test.*
import kotlinx.datetime.LocalDate

class EventFormTest {
    private val day = LocalDate(2026, 12, 27)
    private val form = EventForm.create("a", day, 9).copy(title = "جلسه")
    private val next = Dates.plusDays(day, 1)

    private fun EventForm.ready(vararg others: CalendarEvent) =
        assertIs<EventCheck.Ready>(check(others.toList()))

    private fun EventForm.invalid(reason: EventError) =
        assertEquals(EventCheck.Invalid(reason), check(emptyList()))

    @Test fun validatePersianInputAndFinalHour() {
        val event = form.copy(day = "۱۴۰۵/۱۰/۰۶", start = "۲۳:۳۰", end = "۲۴:۰۰", leads = setOf(0),
            customLead = "۱۲۰", snooze = "۲۰").ready().event
        assertEquals(day, event.date)
        assertEquals(1440, event.end)
        assertEquals(setOf(0, 120), event.leads)
        assertEquals(20, event.snoozeMinutes)
        assertEquals(plannerEnd, form.copy(day = "۱۴۰۸/۱۲/۳۰").ready().event.date)
        assertEquals(event, EventForm.edit(event).ready().event)
    }

    @Test fun rejectsBadFields() {
        form.copy(title = "  ").invalid(EventError.TITLE)
        form.copy(notes = "a".repeat(4001)).invalid(EventError.NOTES)
        form.copy(day = "۱۴۰۵/۱۲/۳۰").invalid(EventError.DATE)
        form.copy(day = "۱۴۰۵/۰۱/۰۱ متن").invalid(EventError.DATE)
        form.copy(day = "۱۴۰۹/۱/۱").invalid(EventError.DATE)
        form.copy(end = "08:59").invalid(EventError.TIME)
        form.copy(frequency = Frequency.WEEKLY, weekdays = emptySet()).invalid(EventError.REPEAT)
        form.copy(frequency = Frequency.MONTHLY, interval = "۰").invalid(EventError.REPEAT)
        form.copy(frequency = Frequency.DAILY, until = "۱۴۰۵/۰۲/۲۶").invalid(EventError.UNTIL)
        form.copy(frequency = Frequency.WEEKLY, weekdays = setOf(next.weekIndex()), until = form.day)
            .invalid(EventError.UNTIL)
        form.copy(leads = (0..7).toSet(), customLead = "9").invalid(EventError.ALERT)
        form.copy(customLead = "۱۰۰۸۱").invalid(EventError.ALERT)
        form.copy(leads = setOf(0), snooze = "۰").invalid(EventError.SNOOZE)
    }

    @Test fun conflictChecksLaterOccurrencesAndIgnoresTouchingEndpoints() {
        val other = CalendarEvent("b", "دیگر", next, 570, 600)
        val daily = form.copy(frequency = Frequency.DAILY)
        assertEquals(next, daily.ready(other).conflict)
        assertNull(daily.copy(until = form.day).ready(other).conflict)
        assertNull(daily.copy(end = "09:30").ready(other).conflict)
        assertNull(form.ready(other).conflict)
    }

    @Test fun editingOneOccurrenceDoesNotConflictWithItself() {
        val original = form.copy(frequency = Frequency.DAILY).ready().event
        val detached = EventForm.edit(original, day, "new")
        assertEquals(Frequency.ONCE, detached.ready(original).event.frequency)
        assertNull(detached.ready(original).conflict)
        assertEquals(next, detached.copy(day = Dates.fromGregorian(next).persian()).ready(original).conflict)
        assertNull(EventForm.edit(original).ready(original).conflict)
    }
}
