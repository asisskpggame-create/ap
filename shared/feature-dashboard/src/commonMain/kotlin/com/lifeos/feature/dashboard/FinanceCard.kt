package com.lifeos.feature.dashboard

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

/** [safeToSpend] is null when the current Jalali month has no income and no expense (NOT zero; ADR-004). */
data class FinanceCardData(val totalBalance: Money, val safeToSpend: Money?)

data class FinanceCard(val state: CardState<FinanceCardData>) : DashboardCard {
    override val id: DashboardCardId get() = DashboardCardId.FINANCE
}

/**
 * P5-1b. Pure function. No non-archived account ⇒ [CardState.NoData] (a missing account is not a zero balance).
 * Month and budget cap come from the same core-domain functions as the finance home screen
 * ([currentJalaliMonth], [monthlyBudgetCap]), so the two screens cannot drift apart (D-20 closed in P5-1i).
 */
fun buildFinanceCard(
    accounts: List<Account>,
    transactions: List<Transaction>,
    debts: List<Debt>,
    budgets: List<Budget>,
    today: LocalDate,
): FinanceCard {
    val active = accounts.filterNot { it.isArchived }
    if (active.isEmpty()) return FinanceCard(CardState.NoData)

    val range = currentJalaliMonth(today)?.range
        ?: return FinanceCard(CardState.Failed(AppError.Validation("Jalali month range is unavailable")))

    return try {
        val total = active.fold(Money.zero()) { sum, account -> sum + accountBalance(account, transactions) }
        val safe = (calculateSafeToSpend(transactions, debts, range, monthlyBudgetCap(budgets)) as? SafeToSpendResult.Ready)
            ?.safeToSpend
        FinanceCard(CardState.Ready(FinanceCardData(total, safe)))
    } catch (e: ArithmeticException) {
        // Money throws on Long overflow; a corrupt database must not crash the dashboard.
        FinanceCard(CardState.Failed(AppError.Validation("An amount overflowed")))
    }
}
