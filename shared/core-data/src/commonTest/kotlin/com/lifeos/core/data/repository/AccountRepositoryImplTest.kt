package com.lifeos.core.data.repository

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.AccountType
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class AccountRepositoryImplTest {
    private val dao = FakeAccountDao()
    private val repo = AccountRepositoryImpl(dao)
    private val acc = Account(AccountId("a1"), "نقد", AccountType.CASH, Money(1_000))

    @Test
    fun emptyListIsSuccess() = runTest {
        assertEquals(emptyList(), repo.getAll().getOrNull())
    }

    @Test
    fun upsertInsertsThenUpdates() = runTest {
        assertTrue(repo.upsert(acc).isSuccess)
        val renamed = acc.copy(name = "کیف پول")
        assertTrue(repo.upsert(renamed).isSuccess)
        assertEquals(1, dao.rows.size)
        assertEquals(renamed, repo.getById(AccountId("a1")).getOrNull())
    }

    @Test
    fun missingAccountIsNotFound() = runTest {
        val r = repo.getById(AccountId("nope"))
        val failure = assertIs<AppResult.Failure>(r)
        assertIs<AppError.NotFound>(failure.error)
    }

    @Test
    fun storageErrorBecomesFailureWithoutLeakingDetails() = runTest {
        dao.failWith = IllegalStateException("card 6037-1234 amount 5000")
        val failure = assertIs<AppResult.Failure>(repo.getAll())
        val error = assertIs<AppError.Storage>(failure.error)
        assertTrue("6037" !in error.message && "5000" !in error.message)
        assertIs<AppResult.Failure>(repo.upsert(acc))
    }
}
