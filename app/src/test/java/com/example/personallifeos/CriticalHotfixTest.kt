package com.example.personallifeos

import com.example.personallifeos.util.JalaliDate
import com.example.personallifeos.util.PersianUtils
import com.example.personallifeos.data.model.ExpenseItem
import com.example.personallifeos.data.model.TransactionType
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CriticalHotfixTest {
    @Test fun realJalaliDateAndRoundTrip() {
        assertEquals(JalaliDate(1403, 1, 1), JalaliDate.fromGregorian(LocalDate.of(2024, 3, 20)))
        assertEquals(JalaliDate(1404, 1, 1), JalaliDate.fromGregorian(LocalDate.of(2025, 3, 21)))
        assertEquals(LocalDate.of(2026, 12, 18), JalaliDate.fromGregorian(LocalDate.of(2026, 12, 18)).toGregorian())
        assertEquals(JalaliDate(1405, 9, 27), JalaliDate.parse("۱۴۰۵/۰۹/۲۷"))
        assertNull(JalaliDate.parse("unknown"))
    }

    @Test fun zeroTransactionsHaveZeroIncomeAndSpendAllowance() {
        assertEquals(0L, PersianUtils.aggregateIncomesToman(emptyList()))
        assertEquals(0L, PersianUtils.calculateSafeToSpend(25_000_000L, emptyList(), emptyList(), 5).safeToSpendToman)
    }

    @Test fun monthlyReportDoesNotIncludeOtherMonths() {
        val current = ExpenseItem("current", "current", 100, "test", "۱۴۰۵/۰۹/۰۱", TransactionType.EXPENSE, false, null)
        val old = current.copy(id = "old", date = "۱۴۰۵/۰۸/۳۰", amount = 999)
        val future = current.copy(id = "future", date = "۱۴۰۵/۰۹/۲۹")
        assertEquals(listOf(current), PersianUtils.expensesThisMonth(listOf(current, old, future), JalaliDate(1405, 9, 27)))
    }
}
