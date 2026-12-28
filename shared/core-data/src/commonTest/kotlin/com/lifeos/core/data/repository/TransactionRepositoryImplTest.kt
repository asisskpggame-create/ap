package com.lifeos.core.data.repository

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.finance.DateRange
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.IdempotencyKey
import com.lifeos.core.domain.model.Income
import com.lifeos.core.domain.model.TransactionId
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TransactionRepositoryImplTest {
    private val dao = FakeTransactionDao()
    private val repo = TransactionRepositoryImpl(dao)
    private val acc = AccountId("a")
    private val key = IdempotencyKey("b".repeat(64))

    private fun expense(id: String, day: Int = 19, k: IdempotencyKey? = null) =
        Expense(TransactionId(id), LocalDate(2026, 12, day), Money(100), acc, idempotencyKey = k)

    @Test
    fun addStoresAndReturnsTrue() = runTest {
        assertEquals(true, repo.add(expense("t1")).getOrNull())
        assertEquals(1, repo.getAll().getOrNull()?.size)
    }

    @Test
    fun sameIdempotencyKeyIsIgnoredAndReturnsFalse() = runTest {
        assertEquals(true, repo.add(expense("t1", k = key)).getOrNull())
        assertEquals(false, repo.add(expense("t2", k = key)).getOrNull())
        assertEquals(1, dao.rows.size)
    }

    @Test
    fun transactionsWithoutKeysNeverCollide() = runTest {
        assertEquals(true, repo.add(expense("t1")).getOrNull())
        assertEquals(true, repo.add(expense("t2")).getOrNull())
        assertEquals(2, dao.rows.size)
    }

    @Test
    fun rangeIncludesBothEndsAndExcludesOutside() = runTest {
        for (d in listOf(9, 10, 15, 20, 21)) repo.add(expense("t$d", d))
        val days = repo.getInRange(DateRange(LocalDate(2026, 12, 10), LocalDate(2026, 12, 20))).getOrNull()!!
            .map { it.date.day }.sorted()
        assertEquals(listOf(10, 15, 20), days)
    }

    @Test
    fun updateMissingIsNotFoundAndExistingWorks() = runTest {
        val failure = assertIs<AppResult.Failure>(repo.update(expense("ghost")))
        assertIs<AppError.NotFound>(failure.error)
        repo.add(expense("t1"))
        val changed = Income(TransactionId("t1"), LocalDate(2026, 12, 19), Money(7), acc)
        assertTrue(repo.update(changed).isSuccess)
        assertEquals(changed, repo.getAll().getOrNull()!!.single())
    }

    @Test
    fun deleteRemovesAndStorageErrorsAreFailures() = runTest {
        repo.add(expense("t1"))
        assertTrue(repo.delete(TransactionId("t1")).isSuccess)
        assertTrue(dao.rows.isEmpty())
        dao.failWith = IllegalStateException("boom")
        assertFalse(repo.add(expense("t2")).isSuccess)
    }
}
