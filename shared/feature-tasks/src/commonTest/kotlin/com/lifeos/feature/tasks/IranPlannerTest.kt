package com.lifeos.feature.tasks

import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.domain.model.*
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IranPlannerTest {
    @Test fun theFinalLeapDayIsReachableButNothingFrom1409IsShown() {
        val last = IranPlanner(JalaliDate(1408, 12, 30))
        assertEquals(LocalDate(2030, 3, 20), last.date)
        assertEquals(last, last.move(1))
        val week = last.copy(weekly = true)
        assertEquals(week, week.move(1))
        assertTrue(week.cells(last.date).none { it.jalaliDate?.year == 1409 })
        for (day in 20..30) {
            var cursor = IranPlanner(JalaliDate(1408, 12, day), weekly = true)
            repeat(3) { cursor = cursor.move(1) }
            assertTrue(cursor.cells(last.date).any { it.jalaliDate == last.selected })
        }
    }

    @Test fun allDaysRemainSelectableAfterThePublishedEditions() {
        for (year in 1407..1408) {
            val days = (1..12).flatMap { IranPlanner(JalaliDate(year, it, 1)).cells(nowruz.date) }
                .mapNotNull { it.gregorianDate }
            assertEquals(if (year == 1408) 366 else 365, days.distinct().size)
            assertTrue(days.zipWithNext().all { (a, b) -> b.toEpochDays() == a.toEpochDays() + 1 })
        }
    }

    private val nowruz = IranPlanner(JalaliDate(1405, 1, 1))

    @Test fun newYearStartsOnSaturdayAndWeekEndsOnFriday() {
        val week = nowruz.copy(weekly = true)
        val days = week.cells(nowruz.date)
        assertEquals(DayOfWeek.SATURDAY, days.first().gregorianDate?.dayOfWeek)
        assertEquals(DayOfWeek.FRIDAY, days.last().gregorianDate?.dayOfWeek)
        assertTrue(days.first().isToday)
        assertEquals(LocalDate(2026, 3, 14), week.move(-1).date)
        assertEquals(nowruz.date, week.move(-1).move(1).date)
    }

    @Test fun esfandLengthRespectsLeapYears() {
        assertEquals(JalaliDate(1404, 12, 29), IranPlanner(JalaliDate(1405, 1, 31)).move(-1).selected)
        assertEquals(JalaliDate(1403, 12, 30), IranPlanner(JalaliDate(1404, 1, 31)).move(-1).selected)
    }

    @Test fun selectedDayAndMarkersAgreeAndIgnoreCancelledOrUnscheduledTasks() {
        val task = Task(TaskId("1"), "خرید", TaskCategory.PERSONAL, TaskPriority.HIGH, dueDate = nowruz.date)
        val tasks = listOf(task, task.copy(id = TaskId("2"), status = TaskStatus.CANCELLED),
            task.copy(id = TaskId("3"), dueDate = null))
        assertEquals(mapOf(nowruz.date to 1), taskCountsByDay(tasks))
        assertEquals(listOf(task), nowruz.agenda(tasks, nowruz.date).map { it.task })
        assertTrue(nowruz.move(1).agenda(tasks, nowruz.date).isEmpty())
    }
}
