package com.lifeos.core.domain.model

import com.lifeos.core.common.money.Money
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TransactionTest {
    private val date = LocalDate(2026, 12, 19)
    private val a = AccountId("acc-1")
    private val b = AccountId("acc-2")

    @Test
    fun expenseAndIncomeRequirePositiveAmount() {
        Expense(TransactionId("t1"), date, Money(1), a)
        Income(TransactionId("t2"), date, Money(1), a)
        for (bad in listOf(0L, -1L)) {
            assertFailsWith<IllegalArgumentException> { Expense(TransactionId("t"), date, Money(bad), a) }
            assertFailsWith<IllegalArgumentException> { Income(TransactionId("t"), date, Money(bad), a) }
            assertFailsWith<IllegalArgumentException> { Transfer(TransactionId("t"), date, Money(bad), a, b) }
        }
    }

    @Test
    fun transferMustBeBetweenTwoDifferentAccounts() {
        Transfer(TransactionId("t"), date, Money(500), a, b)
        assertFailsWith<IllegalArgumentException> { Transfer(TransactionId("t"), date, Money(500), a, a) }
    }

    @Test
    fun transferIsNeitherExpenseNorIncomeByType() {
        val t: Transaction = Transfer(TransactionId("t"), date, Money(500), a, b)
        assertFalse(t is Expense)
        assertFalse(t is Income)
        assertTrue(t is Transfer)
    }

    @Test
    fun categoryAndIdsMustNotBeBlank() {
        assertFailsWith<IllegalArgumentException> { Expense(TransactionId("t"), date, Money(1), a, category = " ") }
        assertFailsWith<IllegalArgumentException> { TransactionId("") }
        assertFailsWith<IllegalArgumentException> { AccountId("   ") }
        assertEquals(null, Expense(TransactionId("t"), date, Money(1), a).category)
    }

    @Test
    fun idempotencyKeyIsLowercaseSha256Hex() {
        val ok = "a".repeat(64)
        assertEquals(ok, IdempotencyKey(ok).value)
        assertEquals(ok, Expense(TransactionId("t"), date, Money(1), a, idempotencyKey = IdempotencyKey(ok)).idempotencyKey?.value)
        assertFailsWith<IllegalArgumentException> { IdempotencyKey("a".repeat(63)) }
        assertFailsWith<IllegalArgumentException> { IdempotencyKey("A".repeat(64)) }
        assertFailsWith<IllegalArgumentException> { IdempotencyKey("g".repeat(64)) }
    }

    @Test
    fun sourceDefaultsToManual() {
        assertEquals(TransactionSource.MANUAL, Expense(TransactionId("t"), date, Money(1), a).source)
    }
}
