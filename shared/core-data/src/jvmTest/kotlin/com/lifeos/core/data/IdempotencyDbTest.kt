package com.lifeos.core.data

import com.lifeos.core.common.money.Money
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.IdempotencyKey
import com.lifeos.core.domain.model.TransactionId
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** Real-database idempotency checks (P1-4c, P1-4d): the unique index must do the work, not application code. */
class IdempotencyDbTest {
    private val day = LocalDate(2026, 12, 19)
    private val acc = AccountId("a")

    private fun tx(id: String, key: String? = null) =
        Expense(TransactionId(id), day, Money(100), acc, idempotencyKey = key?.let { IdempotencyKey(it) }).toEntity()

    private suspend fun withDb(block: suspend (AppDatabase) -> Unit) {
        val db = newInMemoryDatabase()
        try { block(db) } finally { db.close() }
    }

    @Test
    fun sameKeyTwiceStoresOneRow() = runTest {
        withDb { db ->
            val key = "a".repeat(64)
            assertNotEquals(-1L, db.transactionDao().insertIgnore(tx("t1", key)))
            assertEquals(-1L, db.transactionDao().insertIgnore(tx("t2", key)))
            assertEquals(1, db.transactionDao().getAll().size)
        }
    }

    @Test
    fun differentKeysAreBothStored() = runTest {
        withDb { db ->
            db.transactionDao().insertIgnore(tx("t1", "a".repeat(64)))
            db.transactionDao().insertIgnore(tx("t2", "b".repeat(64)))
            assertEquals(2, db.transactionDao().getAll().size)
        }
    }

    @Test
    fun twoTransactionsWithoutKeyAreBothStored() = runTest {
        withDb { db ->
            assertNotEquals(-1L, db.transactionDao().insertIgnore(tx("t1")))
            assertNotEquals(-1L, db.transactionDao().insertIgnore(tx("t2")))
            assertEquals(2, db.transactionDao().getAll().size)
        }
    }
}
