package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.result.AppError
import com.lifeos.core.domain.finance.SafeToSpendResult
import com.lifeos.core.domain.finance.accountBalance
import com.lifeos.core.domain.finance.calculateSafeToSpend
import com.lifeos.core.domain.finance.currentJalaliMonth
import com.lifeos.core.domain.finance.monthlyBudgetCap
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.Transaction
import kotlinx.datetime.LocalDate

/**
 * Pure function (no I/O, no clock): all financial rules stay in core-domain; this only picks the month and assembles.
 *
 * Assumptions (docs/PROGRESS.md P3-1b):
 * - "this month" = the WHOLE Jalali month that contains [today], including days after [today].
 * - balances use ALL transactions (as [accountBalance] defines); archived accounts are neither listed nor summed.
 * - the monthly budget cap passed to Safe-to-Spend is the SUM of all budget limits (null when there is no budget).
 */
internal fun buildFinanceHomeState(
    accounts: List<Account>,
    transactions: List<Transaction>,
    debts: List<Debt>,
    budgets: List<Budget>,
    today: LocalDate,
): FinanceHomeState {
    val current = currentJalaliMonth(today)
        ?: return FinanceHomeState.Failed(AppError.Validation("Jalali month range is unavailable"))
    val month = JalaliMonth(current.year, current.month)
    val range = current.range

    return try {
        val items = accounts
            .filterNot { it.isArchived }
            .map { AccountBalanceItem(it.id, it.name, it.type, accountBalance(it, transactions)) }
        val summary = AccountsSummary(items, items.fold(Money.zero()) { sum, item -> sum + item.balance })

        when (val result = calculateSafeToSpend(transactions, debts, range, monthlyBudgetCap(budgets))) {
            SafeToSpendResult.InsufficientData -> FinanceHomeState.NotEnoughData(month, summary)
            is SafeToSpendResult.Ready -> FinanceHomeState.Ready(month, summary, result.income, result.expense, result)
        }
    } catch (e: ArithmeticException) {
        // Money throws on Long overflow; a corrupt database must not crash the screen.
        FinanceHomeState.Failed(AppError.Validation("An amount overflowed"))
    }
}
