package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Transaction

/**
 * How much of a [budget] was spent in one period. [remaining] is negative when over the limit.
 * [percentUsed] is rounded DOWN and may exceed 100; the whole part is capped at 1,000,000 to rule out overflow.
 */
data class BudgetUsage(val budget: Budget, val spent: Money) {
    val remaining: Money = budget.monthlyLimit - spent
    val isOverLimit: Boolean get() = spent > budget.monthlyLimit
    val percentUsed: Int
        get() {
            val limit = budget.monthlyLimit.amountMinor
            val used = spent.amountMinor
            val whole = (used / limit).coerceAtMost(1_000_000L)
            return (whole * 100 + (used % limit) * 100 / limit).toInt()
        }
}

/**
 * Spending against [budget] inside [range]. Only [Expense] with exactly the same category counts;
 * [com.lifeos.core.domain.model.Income], [com.lifeos.core.domain.model.Transfer] and uncategorised
 * expenses never count (ROADMAP §3 ✅7). Both ends of [range] are inclusive.
 */
fun budgetUsage(budget: Budget, transactions: List<Transaction>, range: DateRange): BudgetUsage {
    val spent = transactions.asSequence()
        .filterIsInstance<Expense>()
        .filter { it.category == budget.category && it.date in range }
        .fold(Money.zero(budget.monthlyLimit.currency)) { sum, tx -> sum + tx.amount }
    return BudgetUsage(budget, spent)
}
