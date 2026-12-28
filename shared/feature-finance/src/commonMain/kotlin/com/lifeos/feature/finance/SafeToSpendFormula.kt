package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.finance.SafeToSpendResult

/** Which number became the cap in ADR-004 step 3: the month's income, or a smaller monthly budget total. */
enum class SafeToSpendCapSource { INCOME, BUDGET }

/**
 * The lines of "cap - expense - upcoming debt = result" in display order (P3-1e). Numbers only; the Persian labels
 * are resources and the UI never recomputes anything (ROADMAP §3 ❌8: no financial logic inside a Composable).
 * [result] may be negative: that is a shortfall and is shown as such, never as zero (ADR-004 step 6).
 */
data class SafeToSpendFormula(
    val capSource: SafeToSpendCapSource,
    val cap: Money,
    val expense: Money,
    val upcomingDebt: Money,
    val result: Money,
) {
    val isShortfall: Boolean get() = result.isNegative
}

fun SafeToSpendResult.Ready.toFormula(): SafeToSpendFormula {
    val budget = budgetCap
    // Mirrors calculateSafeToSpend: the budget only matters when it is positive and strictly below income.
    val source = if (budget != null && budget.isPositive && budget < income) SafeToSpendCapSource.BUDGET else SafeToSpendCapSource.INCOME
    return SafeToSpendFormula(source, effectiveCap, expense, upcomingDebt, safeToSpend)
}
