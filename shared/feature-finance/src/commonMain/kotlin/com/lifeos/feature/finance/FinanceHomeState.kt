package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.result.AppError
import com.lifeos.core.domain.finance.SafeToSpendResult
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.AccountType

/** A Jalali month as the user sees it. The Persian month NAME is a resource, not part of this state (ROADMAP §3 ✅10). */
data class JalaliMonth(val year: Int, val month: Int) {
    init { require(month in 1..12) { "Jalali month must be in 1..12" } }
}

/** Derived balance of one account (ADR-003: balances are never stored). */
data class AccountBalanceItem(
    val id: AccountId,
    val name: String,
    val type: AccountType,
    val balance: Money,
)

/** Balances of the active (non-archived) accounts and their sum. An empty [items] list means "no account yet", not zero. */
data class AccountsSummary(
    val items: List<AccountBalanceItem>,
    val total: Money,
)

/**
 * Everything the finance home screen needs (P3-1a). Never contains Persian text or formatted numbers.
 *
 * - [NotEnoughData]: the current Jalali month has no income and no expense. Balances are still valid, so they are
 *   kept; income/expense/Safe-to-Spend are absent instead of shown as zero (ROADMAP P3-1).
 * - [Failed]: a repository call failed. [AppError] messages never hold amounts or SMS text (ROADMAP §6).
 */
sealed interface FinanceHomeState {
    data object Loading : FinanceHomeState

    data class NotEnoughData(
        val month: JalaliMonth,
        val accounts: AccountsSummary,
    ) : FinanceHomeState

    data class Ready(
        val month: JalaliMonth,
        val accounts: AccountsSummary,
        val income: Money,
        val expense: Money,
        val safeToSpend: SafeToSpendResult.Ready,
    ) : FinanceHomeState

    data class Failed(val error: AppError) : FinanceHomeState
}
