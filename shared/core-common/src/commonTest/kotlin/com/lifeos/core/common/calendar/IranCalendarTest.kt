package com.lifeos.core.common.calendar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IranCalendarTest {
    // Independent transcription from each source page: H = named holiday, + = occasion, . = blank.
    // Each row gives the lunar date on the first day and the day on which the next lunar month starts.
    @Test fun matchesEveryPublishedDayIncludingAnnexes() {
        verify(1405, 1, HijriDate(1447, 10, 1), 30, "HHHH.++....HH.+++++++...H...+++")
        verify(1405, 2, HijriDate(1447, 11, 3), 28, "+++++.+.++++..+..+++.+.++.++.++")
        verify(1405, 3, HijriDate(1447, 12, 5), 26, "+++++H++.++..HH+...++.+..++.+++")
        verify(1405, 4, HijriDate(1448, 1, 7), 25, "+.HH++++.+++.+.+.++.+++.+++..++")
        verify(1405, 5, HijriDate(1448, 2, 8), 23, "...+++.++++.H+++++..HH+..+.+.H+")
        verify(1405, 6, HijriDate(1448, 3, 10), 22, "+++++.+H.+++++..+.+++...+++.+.+")
        verify(1405, 7, HijriDate(1448, 4, 11), 20, "++.++.++++..+++++..+.+++++..+.")
        verify(1405, 8, HijriDate(1448, 5, 12), 20, "++.++.++.+..++...++.+H.+++...+")
        verify(1405, 9, HijriDate(1448, 6, 12), 20, "++.++.+.+++++.++.+++.+..+++.++")
        verify(1405, 10, HijriDate(1448, 7, 12), 20, "+H+++++++.++++.H+.++.++++++.++")
        verify(1405, 11, HijriDate(1448, 8, 12), 19, "+..H.+....++.+....+++H..+..++.")
        verify(1405, 12, HijriDate(1448, 9, 13), 19, "..+.++++H+...+++.+HH+++.+...H")
        verify(1406, 1, HijriDate(1448, 10, 12), 19, "HHHH.++..+.HHH++.++++.+++...+++")
        verify(1406, 2, HijriDate(1448, 11, 14), 18, "+++.+.+.++++..+.++++++++++H++++")
        verify(1406, 3, HijriDate(1448, 12, 15), 16, "+.+H++++.++..HH++..+..+HH++.+++")
        verify(1406, 4, HijriDate(1449, 1, 17), 15, "+...++++++++.+.+++..+++.+++..+.")
        verify(1406, 5, HijriDate(1449, 2, 18), 13, "..H+++.+++HH++++++.H++++.+.+H++")
        verify(1406, 6, HijriDate(1449, 3, 20), 11, "+++++..+.+++++..+++++...+++...+")
        verify(1406, 7, HijriDate(1449, 4, 22), 10, "++.++.++++..+++++..+.+++++..+.")
        verify(1406, 8, HijriDate(1449, 5, 22), 9, "+..++.++.+H.++...++.+..+++++.+")
        verify(1406, 9, HijriDate(1449, 6, 23), 9, "+..++.+.+++++.++.+++H++.+++.++")
        verify(1406, 10, HijriDate(1449, 7, 23), 9, "+.++H++++.+++..++.++.+H.+++.+.")
        verify(1406, 11, HijriDate(1449, 8, 23), 8, "+....+.++.++.+.++.+++H..+++H++")
        verify(1406, 12, HijriDate(1449, 9, 24), 8, "..+.++.HH++.++++++.++++++...H")
    }

    private fun verify(year: Int, month: Int, first: HijriDate, newMoon: Int, marks: String) {
        assertEquals(CalendarDateEngine.monthLength(year, month), marks.length)
        marks.forEachIndexed { i, mark ->
            val date = JalaliDate(year, month, i + 1)
            val actual = requireNotNull(IranCalendar.lookup(date))
            val lunar = when {
                i + 1 < newMoon -> first.copy(day = first.day + i)
                first.month == 12 -> HijriDate(first.year + 1, 1, i + 2 - newMoon)
                else -> HijriDate(first.year, first.month + 1, i + 2 - newMoon)
            }
            assertEquals(lunar, actual.hijri, date.ascii())
            assertEquals(mark == 'H', actual.holiday, date.ascii())
            assertEquals(mark != '.', actual.occasions.isNotEmpty(), date.ascii())
            assertEquals(actual.occasions.distinct(), actual.occasions, date.ascii())
        }
    }

    @Test fun coincidingAndMovingHolidays() {
        val start = IranCalendar.lookup(JalaliDate(1405, 1, 1))!!
        assertTrue("نوروز" in start.occasions && "عید فطر" in start.occasions)
        assertTrue("عید فطر" in IranCalendar.lookup(JalaliDate(1405, 12, 19))!!.occasions)
        assertTrue("عید فطر" in IranCalendar.lookup(JalaliDate(1406, 12, 8))!!.occasions)
        assertTrue("عاشورای حسینی" in IranCalendar.lookup(JalaliDate(1406, 3, 25))!!.occasions)
        assertTrue(IranCalendar.lookup(JalaliDate(1406, 12, 28))!!.occasions.isEmpty())
    }

    @Test fun noFabricatedOccasionsOrLunarDates() {
        for (year in listOf(1404, 1407, 1408, 1409)) assertNull(IranCalendar.lookup(JalaliDate(year, 1, 1)))
        assertNull(IranCalendar.lookup(JalaliDate(1406, 12, 30)))
        assertNull(IranCalendar.lookup(JalaliDate(1405, 13, 1)))
    }
}
