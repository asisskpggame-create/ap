package com.lifeos.core.data.entity

import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.IdempotencyKey
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.TransactionSource
import com.lifeos.core.domain.model.Transfer
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class TransactionMapperTest {
    private val date = LocalDate(2026, 12, 19)
    private val a = AccountId("acc-1")
    private val b = AccountId("acc-2")
    private val key = IdempotencyKey("a".repeat(64))

    private fun roundTrip(t: Transaction) = assertEquals(t, t.toEntity().toDomain())

    @Test
    fun expenseRoundTripFull() = roundTrip(
        Expense(TransactionId("t1"), date, Money(250_000), a, "نان", "خوراک", "یادداشت", TransactionSource.SMS, key),
    )

    @Test
    fun incomeRoundTripMinimal() = roundTrip(Income(TransactionId("t2"), date, Money(1), a))

    @Test
    fun transferRoundTrip() = roundTrip(Transfer(TransactionId("t3"), date, Money(900), a, b, source = TransactionSource.SMS))

    @Test
    fun accountColumnsPerType() {
        val e = Expense(TransactionId("e"), date, Money(5), a).toEntity()
        assertEquals("acc-1", e.fromAccountId); assertNull(e.toAccountId)
        val i = Income(TransactionId("i"), date, Money(5), a).toEntity()
        assertNull(i.fromAccountId); assertEquals("acc-1", i.toAccountId)
        val t = Transfer(TransactionId("t"), date, Money(5), a, b).toEntity()
        assertEquals("acc-1", t.fromAccountId); assertEquals("acc-2", t.toAccountId)
    }

    @Test
    fun dateStoredAsIsoAndNullKeyStaysNull() {
        val e = Expense(TransactionId("e"), date, Money(5), a).toEntity()
        assertEquals("2026-12-19", e.date)
        assertNull(e.idempotencyKey)
    }

    @Test
    fun corruptRowsFailLoudly() {
        val good = Expense(TransactionId("e"), date, Money(5), a).toEntity()
        assertFailsWith<IllegalArgumentException> { good.copy(type = "LOAN").toDomain() }
        assertFailsWith<IllegalArgumentException> { good.copy(fromAccountId = null).toDomain() }
        assertFailsWith<IllegalArgumentException> { good.copy(toAccountId = "acc-2").toDomain() }
        assertFailsWith<IllegalArgumentException> { good.copy(amountMinor = 0).toDomain() }
        assertFailsWith<IllegalArgumentException> { good.copy(source = "FAX").toDomain() }
    }
}
