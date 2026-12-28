package com.lifeos.feature.finance

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.repository.AccountRepository
import com.lifeos.core.domain.repository.BudgetRepository
import com.lifeos.core.domain.repository.DebtRepository
import com.lifeos.core.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.LocalDate

/**
 * State holder of the finance home (P3-1b). Deliberately a plain class, NOT `androidx.lifecycle.ViewModel`: that
 * dependency's version is not verified yet. It owns no coroutine scope: the UI layer calls [refresh] from its own
 * scope, so tests need no dispatcher setup. Wrapping it in a lifecycle ViewModel happens at P3-1g.
 *
 * [today] is injected (no hidden clock, ROADMAP P0-4): the caller supplies the current civil date in Iran's zone.
 */
class FinanceHomeViewModel(
    private val accounts: AccountRepository,
    private val transactions: TransactionRepository,
    private val debts: DebtRepository,
    private val budgets: BudgetRepository,
    private val today: () -> LocalDate,
) {
    private val mutableState = MutableStateFlow<FinanceHomeState>(FinanceHomeState.Loading)
    val state: StateFlow<FinanceHomeState> = mutableState.asStateFlow()

    /** Reloads everything and replaces [state]. Does not flash [FinanceHomeState.Loading] again after the first load. */
    suspend fun refresh() {
        val accountsResult = accounts.getAll()
        val transactionsResult = transactions.getAll()
        val debtsResult = debts.getAll()
        val budgetsResult = budgets.getAll()

        mutableState.value = if (
            accountsResult is AppResult.Success && transactionsResult is AppResult.Success &&
            debtsResult is AppResult.Success && budgetsResult is AppResult.Success
        ) {
            buildFinanceHomeState(accountsResult.value, transactionsResult.value, debtsResult.value, budgetsResult.value, today())
        } else {
            val error = listOf<AppResult<*>>(accountsResult, transactionsResult, debtsResult, budgetsResult)
                .filterIsInstance<AppResult.Failure>()
                .firstOrNull()?.error
                ?: AppError.Storage("Unknown failure")
            FinanceHomeState.Failed(error)
        }
    }
}
