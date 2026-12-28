package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.AccountType
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountBalanceTest {
    private val day = LocalDate(2026, 12, 19)
    private val a = Account(AccountId("a"), "A", AccountType.BANK_ACCOUNT, openingBalance = Money(1_000))
    private val b = Account(AccountId("b"), "B", AccountType.CASH)

    private fun income(id: String, acc: String, amount: Long) =
        Income(TransactionId(id), day, Money(amount), AccountId(acc))

    private fun expense(id: String, acc: String, amount: Long) =
        Expense(TransactionId(id), day, Money(amount), AccountId(acc))

    private fun transfer(id: String, from: String, to: String, amount: Long) =
        Transfer(TransactionId(id), day, Money(amount), AccountId(from), AccountId(to))

    @Test
    fun noTransactionsEqualsOpeningBalance() {
        assertEquals(Money(1_000), accountBalance(a, emptyList()))
    }

    @Test
    fun incomeAndExpenseOfThisAccount() {
        val txs: List<Transaction> = listOf(income("1", "a", 500), expense("2", "a", 200))
        assertEquals(Money(1_300), accountBalance(a, txs))
    }

    @Test
    fun transferMovesMoneyBetweenBothAccounts() {
        val txs: List<Transaction> = listOf(transfer("1", "a", "b", 300))
        assertEquals(Money(700), accountBalance(a, txs))
        assertEquals(Money(300), accountBalance(b, txs))
    }

    @Test
    fun otherAccountsTransactionsAreIgnored() {
        val txs: List<Transaction> = listOf(income("1", "b", 999), expense("2", "b", 5))
        assertEquals(Money(1_000), accountBalance(a, txs))
    }

    @Test
    fun balanceMayGoNegative() {
        assertEquals(Money(-500), accountBalance(a, listOf(expense("1", "a", 1_500))))
    }
}
