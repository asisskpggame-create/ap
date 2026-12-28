package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.finance.SafeToSpendResult
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.AccountType
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.Transfer
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/**
 * Calendar anchors (ADR/PROGRESS P0-4): 1405/09/27 = 2026-12-18, so Jalali month 1405/09 is exactly
 * 2026-11-22 .. 2026-12-21 (30 days) and 1405/10 starts on 2026-12-22.
 */
class FinanceHomeViewModelTest {
    private fun toman(value: Long) = Money.of(value, MoneyUnit.TOMAN)

    private val cash = Account(AccountId("cash"), "نقد", AccountType.CASH, toman(1_000))
    private val bank = Account(AccountId("bank"), "بانک", AccountType.BANK_ACCOUNT, toman(5_000))
    private val archived = Account(AccountId("old"), "قدیمی", AccountType.OTHER, toman(777), isArchived = true)

    private fun income(id: String, amount: Long, date: LocalDate, into: Account = bank) =
        Income(TransactionId(id), date, toman(amount), into.id)

    private fun expense(id: String, amount: Long, date: LocalDate, from: Account = cash) =
        Expense(TransactionId(id), date, toman(amount), from.id)

    private fun debt(id: String, kind: DebtKind, total: Long, due: LocalDate?, paid: Long = 0) = Debt(
        id = DebtId(id), title = "t", kind = kind, counterparty = "x", total = toman(total), dueDate = due,
        payments = if (paid > 0) listOf(DebtPayment(DebtPaymentId("$id-p"), LocalDate(2026, 12, 2), toman(paid))) else emptyList(),
    )

    private val today = LocalDate(2026, 12, 20)
    private val month = JalaliMonth(1405, 9)

    private class Fixture(
        accounts: AppResult<List<Account>> = AppResult.Success(emptyList()),
        transactions: AppResult<List<Transaction>> = AppResult.Success(emptyList()),
        debts: AppResult<List<Debt>> = AppResult.Success(emptyList()),
        budgets: AppResult<List<Budget>> = AppResult.Success(emptyList()),
        today: LocalDate,
    ) {
        val accountRepo = FakeAccountRepository(accounts)
        val transactionRepo = FakeTransactionRepository(transactions)
        val debtRepo = FakeDebtRepository(debts)
        val budgetRepo = FakeBudgetRepository(budgets)
        val vm = FinanceHomeViewModel(accountRepo, transactionRepo, debtRepo, budgetRepo) { today }
    }

    private fun ok(vararg accounts: Account) = AppResult.Success(accounts.toList())

    @Test
    fun startsInLoading() {
        assertEquals(FinanceHomeState.Loading, Fixture(today = today).vm.state.value)
    }

    @Test
    fun readyStateForTheCurrentJalaliMonth() = runTest {
        val txs: List<Transaction> = listOf(
            income("salary", 10_000, LocalDate(2026, 12, 1)),
            expense("shop", 2_000, LocalDate(2026, 12, 5)),
            expense("lastMonth", 300, LocalDate(2026, 11, 21)), // 1405/08/30: outside the month, still in the balance
            Transfer(TransactionId("move"), LocalDate(2026, 12, 10), toman(1_500), bank.id, cash.id),
        )
        val debts = listOf(
            debt("due", DebtKind.OWED_BY_ME, 3_000, LocalDate(2026, 12, 15), paid = 1_000), // remaining 2_000: counts
            debt("later", DebtKind.OWED_BY_ME, 9_000, LocalDate(2027, 2, 1)),               // due after the month: ignored
            debt("noDate", DebtKind.OWED_BY_ME, 500, null),                                  // no due date: counts
            debt("mine", DebtKind.OWED_TO_ME, 4_000, LocalDate(2026, 12, 15)),               // receivable: ignored
        )
        val f = Fixture(ok(cash, bank, archived), AppResult.Success(txs), AppResult.Success(debts), today = today)

        f.vm.refresh()

        val expectedIncome = toman(10_000)
        val expectedExpense = toman(2_000)
        assertEquals(
            FinanceHomeState.Ready(
                month = month,
                accounts = AccountsSummary(
                    items = listOf(
                        AccountBalanceItem(cash.id, "نقد", AccountType.CASH, toman(200)),     // 1000 - 2000 - 300 + 1500
                        AccountBalanceItem(bank.id, "بانک", AccountType.BANK_ACCOUNT, toman(13_500)), // 5000 + 10000 - 1500
                    ),
                    total = toman(13_700), // the archived account is neither listed nor summed
                ),
                income = expectedIncome,
                expense = expectedExpense,
                safeToSpend = SafeToSpendResult.Ready(
                    income = expectedIncome,
                    expense = expectedExpense,
                    budgetCap = null,
                    effectiveCap = expectedIncome,
                    upcomingDebt = toman(2_500),
                    safeToSpend = toman(5_500), // 10000 - 2000 - 2500
                ),
            ),
            f.vm.state.value,
        )
    }

    @Test
    fun budgetTotalCapsTheSafeToSpend() = runTest {
        val budgets = listOf(Budget(BudgetId("b1"), "food", toman(3_000)), Budget(BudgetId("b2"), "rent", toman(4_000)))
        val txs: List<Transaction> = listOf(income("salary", 10_000, LocalDate(2026, 12, 1)), expense("shop", 2_000, LocalDate(2026, 12, 5)))
        val f = Fixture(ok(cash, bank), AppResult.Success(txs), budgets = AppResult.Success(budgets), today = today)

        f.vm.refresh()

        val ready = assertIs<FinanceHomeState.Ready>(f.vm.state.value)
        assertEquals(toman(7_000), ready.safeToSpend.budgetCap)
        assertEquals(toman(7_000), ready.safeToSpend.effectiveCap)
        assertEquals(toman(5_000), ready.safeToSpend.safeToSpend) // 7000 - 2000 - 0
    }

    @Test
    fun monthWithoutIncomeOrExpenseIsNotEnoughDataButKeepsTheBalances() = runTest {
        val txs: List<Transaction> = listOf(expense("lastMonth", 300, LocalDate(2026, 11, 21)))
        val f = Fixture(ok(cash, bank), AppResult.Success(txs), today = today)

        f.vm.refresh()

        assertEquals(
            FinanceHomeState.NotEnoughData(
                month,
                AccountsSummary(
                    listOf(
                        AccountBalanceItem(cash.id, "نقد", AccountType.CASH, toman(700)),
                        AccountBalanceItem(bank.id, "بانک", AccountType.BANK_ACCOUNT, toman(5_000)),
                    ),
                    toman(5_700),
                ),
            ),
            f.vm.state.value,
        )
    }

    @Test
    fun noDataAtAllIsNotEnoughDataWithAnEmptyAccountList() = runTest {
        val f = Fixture(today = today)

        f.vm.refresh()

        assertEquals(FinanceHomeState.NotEnoughData(month, AccountsSummary(emptyList(), Money.zero())), f.vm.state.value)
    }

    @Test
    fun aTransferOnlyMonthIsNotEnoughData() = runTest {
        val txs: List<Transaction> = listOf(Transfer(TransactionId("move"), LocalDate(2026, 12, 10), toman(1_500), bank.id, cash.id))
        val f = Fixture(ok(cash, bank), AppResult.Success(txs), today = today)

        f.vm.refresh()

        assertIs<FinanceHomeState.NotEnoughData>(f.vm.state.value)
    }

    @Test
    fun lastDayOfAJalaliMonthBelongsToThatMonthAndTheNextDayToTheNext() = runTest {
        val txs: List<Transaction> = listOf(income("edge", 10, LocalDate(2026, 12, 21)))

        val onLastDay = Fixture(ok(bank), AppResult.Success(txs), today = LocalDate(2026, 12, 21))
        onLastDay.vm.refresh()
        assertEquals(JalaliMonth(1405, 9), assertIs<FinanceHomeState.Ready>(onLastDay.vm.state.value).month)

        val nextDay = Fixture(ok(bank), AppResult.Success(txs), today = LocalDate(2026, 12, 22))
        nextDay.vm.refresh()
        assertEquals(JalaliMonth(1405, 10), assertIs<FinanceHomeState.NotEnoughData>(nextDay.vm.state.value).month)
    }

    @Test
    fun everyRepositoryFailureBecomesAFailedState() = runTest {
        val error = AppError.Storage("boom")
        val failure = AppResult.Failure(error)
        listOf(
            Fixture(accounts = failure, today = today),
            Fixture(transactions = failure, today = today),
            Fixture(debts = failure, today = today),
            Fixture(budgets = failure, today = today),
        ).forEach { f ->
            f.vm.refresh()
            assertEquals(FinanceHomeState.Failed(error), f.vm.state.value)
        }
    }

    @Test
    fun moneyOverflowBecomesAValidationFailureInsteadOfACrash() = runTest {
        val big = Account(AccountId("big"), "x", AccountType.OTHER, Money(Long.MAX_VALUE))
        val txs: List<Transaction> = listOf(Income(TransactionId("one"), LocalDate(2026, 12, 1), Money(1), big.id))
        val f = Fixture(ok(big), AppResult.Success(txs), today = today)

        f.vm.refresh()

        val failed = assertIs<FinanceHomeState.Failed>(f.vm.state.value)
        assertIs<AppError.Validation>(failed.error)
    }

    @Test
    fun refreshAgainReflectsNewData() = runTest {
        val f = Fixture(ok(bank), today = today)
        f.vm.refresh()
        assertIs<FinanceHomeState.NotEnoughData>(f.vm.state.value)

        f.transactionRepo.result = AppResult.Success(listOf(income("salary", 10_000, LocalDate(2026, 12, 1))))
        f.vm.refresh()

        assertEquals(toman(10_000), assertIs<FinanceHomeState.Ready>(f.vm.state.value).income)
    }
}
