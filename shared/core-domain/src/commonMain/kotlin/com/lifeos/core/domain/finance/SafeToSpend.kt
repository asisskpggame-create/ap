package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction

/** Result of [calculateSafeToSpend]. Formula: docs/ADR-004. No Persian text here; the UI builds the explanation. */
sealed interface SafeToSpendResult {
    /** No income and no expense inside the range: "not enough data", which is NOT the same as zero. */
    data object InsufficientData : SafeToSpendResult

    /**
     * [safeToSpend] = [effectiveCap] - [expense] - [upcomingDebt]. It may be NEGATIVE (a shortfall); it is never clamped to zero.
     * [budgetCap] is the optional monthly budget total that was passed in (null = none).
     */
    data class Ready(
        val income: Money,
        val expense: Money,
        val budgetCap: Money?,
        val effectiveCap: Money,
        val upcomingDebt: Money,
        val safeToSpend: Money,
    ) : SafeToSpendResult
}

fun calculateSafeToSpend(
    transactions: List<Transaction>,
    debts: List<Debt>,
    range: DateRange,
    monthlyBudgetCap: Money? = null,
): SafeToSpendResult {
    val hasData = transactions.any { (it is Income || it is Expense) && it.date in range }
    if (!hasData) return SafeToSpendResult.InsufficientData

    val income = totalIncome(transactions, range)
    val expense = totalExpense(transactions, range)
    val effectiveCap = if (monthlyBudgetCap != null && monthlyBudgetCap.isPositive) minOf(income, monthlyBudgetCap) else income
    val dueSoon = debts.filter { it.dueDate == null || it.dueDate <= range.end }
    val upcomingDebt = totalRemaining(dueSoon, DebtKind.OWED_BY_ME)

    return SafeToSpendResult.Ready(
        income = income,
        expense = expense,
        budgetCap = monthlyBudgetCap,
        effectiveCap = effectiveCap,
        upcomingDebt = upcomingDebt,
        safeToSpend = effectiveCap - expense - upcomingDebt,
    )
}
