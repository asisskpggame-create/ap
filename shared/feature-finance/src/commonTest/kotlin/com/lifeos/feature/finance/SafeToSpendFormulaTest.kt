package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.finance.SafeToSpendResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SafeToSpendFormulaTest {
    private fun ready(income: Long, budgetCap: Long?, effectiveCap: Long, expense: Long = 2_000, debt: Long = 500) =
        SafeToSpendResult.Ready(
            income = Money(income),
            expense = Money(expense),
            budgetCap = budgetCap?.let { Money(it) },
            effectiveCap = Money(effectiveCap),
            upcomingDebt = Money(debt),
            safeToSpend = Money(effectiveCap - expense - debt),
        )

    @Test
    fun noBudgetMeansTheCapIsTheIncome() {
        val formula = ready(income = 10_000, budgetCap = null, effectiveCap = 10_000).toFormula()
        assertEquals(SafeToSpendCapSource.INCOME, formula.capSource)
        assertEquals(Money(10_000), formula.cap)
    }

    @Test
    fun aSmallerBudgetBecomesTheCap() {
        val formula = ready(income = 10_000, budgetCap = 7_000, effectiveCap = 7_000).toFormula()
        assertEquals(SafeToSpendCapSource.BUDGET, formula.capSource)
        assertEquals(Money(7_000), formula.cap)
    }

    @Test
    fun aBiggerOrEqualBudgetDoesNotChangeTheCap() {
        assertEquals(SafeToSpendCapSource.INCOME, ready(income = 10_000, budgetCap = 12_000, effectiveCap = 10_000).toFormula().capSource)
        assertEquals(SafeToSpendCapSource.INCOME, ready(income = 10_000, budgetCap = 10_000, effectiveCap = 10_000).toFormula().capSource)
    }

    @Test
    fun aNonPositiveBudgetIsIgnoredLikeInTheDomainRule() {
        val formula = ready(income = 10_000, budgetCap = 0, effectiveCap = 10_000).toFormula()
        assertEquals(SafeToSpendCapSource.INCOME, formula.capSource)
    }

    @Test
    fun linesMatchTheResultFields() {
        val formula = ready(income = 10_000, budgetCap = null, effectiveCap = 10_000, expense = 2_000, debt = 2_500).toFormula()
        assertEquals(Money(2_000), formula.expense)
        assertEquals(Money(2_500), formula.upcomingDebt)
        assertEquals(Money(5_500), formula.result)
    }

    @Test
    fun negativeResultIsAShortfallAndZeroIsNot() {
        assertTrue(ready(income = 1_000, budgetCap = null, effectiveCap = 1_000, expense = 2_000, debt = 0).toFormula().isShortfall)
        assertFalse(ready(income = 2_000, budgetCap = null, effectiveCap = 2_000, expense = 2_000, debt = 0).toFormula().isShortfall)
    }
}
