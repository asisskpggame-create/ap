package com.lifeos.feature.finance

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.finance.DateRange
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.repository.AccountRepository
import com.lifeos.core.domain.repository.BudgetRepository
import com.lifeos.core.domain.repository.DebtRepository
import com.lifeos.core.domain.repository.TransactionRepository

/** Only `getAll` is used by the finance home; every other method fails loudly so an accidental call is noticed. */
private fun unused(): Nothing = throw UnsupportedOperationException("not used by FinanceHomeViewModel")

class FakeAccountRepository(var result: AppResult<List<Account>> = AppResult.Success(emptyList())) : AccountRepository {
    override suspend fun getAll() = result
    override suspend fun getById(id: AccountId): AppResult<Account> = unused()
    override suspend fun upsert(account: Account): AppResult<Unit> = unused()
}

class FakeTransactionRepository(var result: AppResult<List<Transaction>> = AppResult.Success(emptyList())) : TransactionRepository {
    override suspend fun getAll() = result
    override suspend fun getInRange(range: DateRange): AppResult<List<Transaction>> = unused()
    override suspend fun add(transaction: Transaction): AppResult<Boolean> = unused()
    override suspend fun update(transaction: Transaction): AppResult<Unit> = unused()
    override suspend fun delete(id: TransactionId): AppResult<Unit> = unused()
}

class FakeDebtRepository(var result: AppResult<List<Debt>> = AppResult.Success(emptyList())) : DebtRepository {
    override suspend fun getAll() = result
    override suspend fun getById(id: DebtId): AppResult<Debt> = unused()
    override suspend fun upsert(debt: Debt): AppResult<Unit> = unused()
    override suspend fun addPayment(debtId: DebtId, payment: DebtPayment): AppResult<Unit> = unused()
    override suspend fun delete(id: DebtId): AppResult<Unit> = unused()
}

class FakeBudgetRepository(var result: AppResult<List<Budget>> = AppResult.Success(emptyList())) : BudgetRepository {
    override suspend fun getAll() = result
    override suspend fun upsert(budget: Budget): AppResult<Unit> = unused()
    override suspend fun delete(id: BudgetId): AppResult<Unit> = unused()
}
