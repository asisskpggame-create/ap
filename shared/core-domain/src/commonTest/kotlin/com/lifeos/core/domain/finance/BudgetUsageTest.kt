package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BudgetUsageTest {
    private val range = DateRange(LocalDate(2026, 12, 1), LocalDate(2026, 12, 31))
    private val inside = LocalDate(2026, 12, 10)
    private val acc = AccountId("a")
    private val other = AccountId("b")
    private val food = Budget(BudgetId("b1"), "خوراک", Money(1_000))

    private fun expense(id: String, amount: Long, category: String? = "خوراک", date: LocalDate = inside) =
        Expense(TransactionId(id), date, Money(amount), acc, category = category)

    @Test
    fun noTransactionsMeansZeroSpent() {
        val u = budgetUsage(food, emptyList(), range)
        assertEquals(Money.zero(), u.spent)
        assertEquals(Money(1_000), u.remaining)
        assertEquals(0, u.percentUsed)
        assertFalse(u.isOverLimit)
    }

    @Test
    fun onlyExpensesOfTheSameCategoryCount() {
        val txs = listOf(
            expense("e1", 300),
            expense("e2", 200),
            expense("e3", 999, category = "حمل‌ونقل"),
            expense("e4", 999, category = null),
            Income(TransactionId("i1"), inside, Money(999), acc, category = "خوراک"),
            Transfer(TransactionId("t1"), inside, Money(999), acc, other, category = "خوراک"),
        )
        val u = budgetUsage(food, txs, range)
        assertEquals(Money(500), u.spent)
        assertEquals(Money(500), u.remaining)
        assertEquals(50, u.percentUsed)
    }

    @Test
    fun rangeIsInclusiveAndOutsideDatesAreIgnored() {
        val txs = listOf(
            expense("e1", 10, date = LocalDate(2026, 12, 1)),
            expense("e2", 20, date = LocalDate(2026, 12, 31)),
            expense("e3", 999, date = LocalDate(2026, 11, 30)),
            expense("e4", 999, date = LocalDate(2027, 1, 1)),
        )
        assertEquals(Money(30), budgetUsage(food, txs, range).spent)
    }

    @Test
    fun percentIsRoundedDown() {
        assertEquals(33, BudgetUsage(Budget(BudgetId("b"), "x", Money(3)), Money(1)).percentUsed)
        assertEquals(99, BudgetUsage(food, Money(999)).percentUsed)
    }

    @Test
    fun exactlyAtLimitIsNotOver() {
        val u = budgetUsage(food, listOf(expense("e1", 1_000)), range)
        assertEquals(100, u.percentUsed)
        assertEquals(Money.zero(), u.remaining)
        assertFalse(u.isOverLimit)
    }

    @Test
    fun overLimitHasNegativeRemainingAndPercentAbove100() {
        val u = budgetUsage(food, listOf(expense("e1", 1_500)), range)
        assertTrue(u.isOverLimit)
        assertEquals(Money(-500), u.remaining)
        assertEquals(150, u.percentUsed)
    }

    @Test
    fun hugeSpendingDoesNotOverflowPercent() {
        val tiny = Budget(BudgetId("b"), "x", Money(1))
        assertTrue(BudgetUsage(tiny, Money(Long.MAX_VALUE)).percentUsed > 0)
    }
}
