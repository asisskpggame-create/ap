package com.lifeos.core.domain.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class TotalsTest {
    private val range = DateRange(LocalDate(2026, 12, 1), LocalDate(2026, 12, 31))
    private val acc = AccountId("a")
    private val other = AccountId("b")

    private fun income(id: String, date: LocalDate, amount: Long) = Income(TransactionId(id), date, Money(amount), acc)
    private fun expense(id: String, date: LocalDate, amount: Long) = Expense(TransactionId(id), date, Money(amount), acc)
    private fun transfer(id: String, date: LocalDate, amount: Long) =
        Transfer(TransactionId(id), date, Money(amount), acc, other)

    @Test
    fun emptyListGivesZero() {
        assertEquals(Money.zero(), totalIncome(emptyList(), range))
        assertEquals(Money.zero(), totalExpense(emptyList(), range))
    }

    @Test
    fun sumsOnlyTheMatchingType() {
        val d = LocalDate(2026, 12, 10)
        val txs: List<Transaction> = listOf(income("1", d, 500), income("2", d, 300), expense("3", d, 200))
        assertEquals(Money(800), totalIncome(txs, range))
        assertEquals(Money(200), totalExpense(txs, range))
    }

    @Test
    fun transferIsNeitherIncomeNorExpense() {
        val txs: List<Transaction> = listOf(transfer("1", LocalDate(2026, 12, 10), 9_999))
        assertEquals(Money.zero(), totalIncome(txs, range))
        assertEquals(Money.zero(), totalExpense(txs, range))
    }

    @Test
    fun rangeBoundariesAreInclusiveAndNeighbourDaysExcluded() {
        val txs: List<Transaction> = listOf(
            expense("1", LocalDate(2026, 11, 30), 1),
            expense("2", LocalDate(2026, 12, 1), 10),
            expense("3", LocalDate(2026, 12, 31), 100),
            expense("4", LocalDate(2027, 1, 1), 1_000),
        )
        assertEquals(Money(110), totalExpense(txs, range))
    }
}
