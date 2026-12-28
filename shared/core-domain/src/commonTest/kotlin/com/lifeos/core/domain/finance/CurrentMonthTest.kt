package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Anchor (docs/PROGRESS P3-1b): Jalali month 1405/09 = 2026-11-22 .. 2026-12-21. */
class CurrentMonthTest {
    private fun toman(v: Long) = Money.of(v, MoneyUnit.TOMAN)
    private fun budget(id: String, category: String, limit: Money) = Budget(BudgetId(id), category, limit)

    @Test
    fun midMonthDateGivesTheWholeMonth() {
        val month = assertNotNull(currentJalaliMonth(LocalDate(2026, 12, 20)))
        assertEquals(1405, month.year)
        assertEquals(9, month.month)
        assertEquals(DateRange(LocalDate(2026, 11, 22), LocalDate(2026, 12, 21)), month.range)
    }

    @Test
    fun firstAndLastDayOfTheMonthStayInThatMonth() {
        assertEquals(9, assertNotNull(currentJalaliMonth(LocalDate(2026, 11, 22))).month)
        assertEquals(9, assertNotNull(currentJalaliMonth(LocalDate(2026, 12, 21))).month)
        assertEquals(10, assertNotNull(currentJalaliMonth(LocalDate(2026, 12, 22))).month)
    }

    @Test
    fun noBudgetMeansNullNotZero() {
        assertNull(monthlyBudgetCap(emptyList()))
    }

    @Test
    fun capIsTheSumOfAllLimits() {
        val cap = monthlyBudgetCap(listOf(budget("b1", "food", toman(2_000)), budget("b2", "fun", toman(500))))
        assertEquals(toman(2_500), cap)
    }

    @Test
    fun overflowThrowsInsteadOfWrappingAround() {
        val huge = Money(Long.MAX_VALUE)
        assertFailsWith<ArithmeticException> {
            monthlyBudgetCap(listOf(budget("b1", "a", huge), budget("b2", "b", Money(1))))
        }
    }
}
