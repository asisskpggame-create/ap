package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.finance.BudgetUsage
import com.lifeos.core.domain.finance.DateRange
import com.lifeos.core.domain.finance.budgetUsage
import com.lifeos.core.domain.finance.totalExpense
import com.lifeos.core.domain.finance.totalIncome
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Transaction

/** One report line: [category] null = expenses without a category. [usage] is null when the category has no budget. */
data class CategoryReportRow(val category: String?, val spent: Money, val usage: BudgetUsage?)

/**
 * P3-4e. [rows] = every budgeted category (even with zero spending) plus every category/uncategorised bucket that has
 * expenses in the range. Sorted by [CategoryReportRow.spent] descending, then category name, uncategorised last on ties.
 * [income]/[expense] are the core-domain totals, so Transfers are excluded everywhere (ROADMAP §3 ✅7).
 */
data class MonthlyReport(val income: Money, val expense: Money, val rows: List<CategoryReportRow>)

/** Pure; the caller builds [range] with `jalaliMonthRange` so months can never be mixed. */
fun buildMonthlyReport(budgets: List<Budget>, transactions: List<Transaction>, range: DateRange): MonthlyReport {
    val usageByCategory = budgets.associate { it.category to budgetUsage(it, transactions, range) }
    val spentByCategory = transactions.asSequence()
        .filterIsInstance<Expense>()
        .filter { it.date in range }
        .groupBy { it.category }
        .mapValues { (_, list) -> list.fold(Money.zero()) { sum, tx -> sum + tx.amount } }

    val categories = (usageByCategory.keys + spentByCategory.keys)
    val rows = categories.map { category ->
        val usage = category?.let { usageByCategory[it] }
        CategoryReportRow(category, usage?.spent ?: spentByCategory[category] ?: Money.zero(), usage)
    }.sortedWith(compareByDescending<CategoryReportRow> { it.spent }.thenBy { it.category == null }.thenBy { it.category ?: "" })

    return MonthlyReport(totalIncome(transactions, range), totalExpense(transactions, range), rows)
}
