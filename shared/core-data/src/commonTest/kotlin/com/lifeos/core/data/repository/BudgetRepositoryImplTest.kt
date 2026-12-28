package com.lifeos.core.data.repository

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Budget
import com.lifeos.core.domain.model.BudgetId
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BudgetRepositoryImplTest {
    private val dao = FakeBudgetDao()
    private val repo = BudgetRepositoryImpl(dao)
    private val food = Budget(BudgetId("b1"), "خوراک", Money(5_000_000))

    @Test
    fun emptyListIsSuccess() = runTest {
        assertEquals(emptyList(), repo.getAll().getOrNull())
    }

    @Test
    fun upsertInsertsThenUpdates() = runTest {
        assertTrue(repo.upsert(food).isSuccess)
        val raised = food.copy(monthlyLimit = Money(6_000_000))
        assertTrue(repo.upsert(raised).isSuccess)
        assertEquals(1, dao.rows.size)
        assertEquals(listOf(raised), repo.getAll().getOrNull())
    }

    @Test
    fun deleteRemovesTheBudget() = runTest {
        repo.upsert(food)
        assertTrue(repo.delete(BudgetId("b1")).isSuccess)
        assertTrue(dao.rows.isEmpty())
    }

    @Test
    fun storageErrorBecomesFailureWithoutLeakingDetails() = runTest {
        dao.failWith = IllegalStateException("amount 5000000")
        val failure = assertIs<AppResult.Failure>(repo.getAll())
        val error = assertIs<AppError.Storage>(failure.error)
        assertTrue("5000000" !in error.message)
        assertIs<AppResult.Failure>(repo.upsert(food))
        assertIs<AppResult.Failure>(repo.delete(BudgetId("b1")))
    }
}
