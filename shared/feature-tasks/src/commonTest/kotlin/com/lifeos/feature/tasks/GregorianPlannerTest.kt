package com.lifeos.feature.tasks

import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.planner.plannerEnd
import kotlinx.datetime.LocalDate
import kotlin.test.*

class GregorianPlannerTest {
    @Test fun leapDayAndSaturdayGrid() {
        val leap = LocalDate(2028, 2, 29)
        val january = IranPlanner(Dates.fromGregorian(LocalDate(2028, 1, 31)))
        assertEquals(leap, january.navigate(CalendarView.MONTH, 1, true).date)
        val grid = gregorianGrid(2028, 2, leap)
        assertEquals(0, grid.size % 7)
        assertEquals(29, grid.count { it.gregorianDate != null })
        assertEquals(Dates.iranianWeekdayIndex(LocalDate(2028, 2, 1).dayOfWeek), grid.indexOfFirst { it.gregorianDate != null })
        assertEquals(LocalDate(2027, 2, 28), gregorianPick(2027, 2, 29))
    }

    @Test fun boundsRespectIranianPlanner() {
        val last = IranPlanner(IranPlanner.lastDay)
        assertEquals(last, last.navigate(CalendarView.MONTH, 1, true))
        assertEquals(plannerEnd, gregorianGrid(plannerEnd.year, plannerEnd.month.ordinal + 1, plannerEnd)
            .mapNotNull { it.gregorianDate }.last())
        assertNull(gregorianPick(firstPlannerDate.year - 1, 12, 31))
    }
}
