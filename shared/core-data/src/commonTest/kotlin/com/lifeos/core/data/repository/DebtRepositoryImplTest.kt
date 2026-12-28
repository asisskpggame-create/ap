package com.lifeos.core.data.repository

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DebtRepositoryImplTest {
    private val dao = FakeDebtDao()
    private val tx = DirectTransactions()
    private val repo = DebtRepositoryImpl(dao, tx)
    private val day = LocalDate(2026, 12, 1)

    private fun pay(id: String, amount: Long) = DebtPayment(DebtPaymentId(id), day, Money(amount))
    private fun debt(id: String = "d1", title: String = "وام", total: Long = 1_000, p: List<DebtPayment> = emptyList()) =
        Debt(DebtId(id), title, DebtKind.OWED_BY_ME, "علی", Money(total), null, p)

    @Test
    fun emptyListIsSuccess() = runTest {
        assertEquals(emptyList(), repo.getAll().getOrNull())
    }

    @Test
    fun upsertThenGetKeepsPaymentsInOrder() = runTest {
        val d = debt("d1", p = listOf(pay("p2", 100), pay("p1", 200)))
        assertTrue(repo.upsert(d).isSuccess)
        assertEquals(d, repo.getById(DebtId("d1")).getOrNull())
    }

    @Test
    fun upsertAgainReplacesPaymentsAndHeader() = runTest {
        repo.upsert(debt("d1", p = listOf(pay("p1", 100))))
        val changed = debt("d1", title = "وام جدید", p = listOf(pay("p3", 300)))
        assertTrue(repo.upsert(changed).isSuccess)
        assertEquals(1, dao.debtRows.size)
        assertEquals(listOf("p3"), dao.paymentRows.keys.toList())
        assertEquals(changed, repo.getById(DebtId("d1")).getOrNull())
    }

    @Test
    fun getAllGroupsPaymentsPerDebt() = runTest {
        repo.upsert(debt("d1", title = "الف", p = listOf(pay("p1", 100))))
        repo.upsert(debt("d2", title = "ب", p = listOf(pay("p2", 50), pay("p3", 60))))
        val all = repo.getAll().getOrNull().orEmpty()
        assertEquals(listOf("d1", "d2"), all.map { it.id.value })
        assertEquals(listOf(1, 2), all.map { it.payments.size })
    }

    @Test
    fun missingDebtIsNotFound() = runTest {
        val failure = assertIs<AppResult.Failure>(repo.getById(DebtId("nope")))
        assertIs<AppError.NotFound>(failure.error)
    }

    @Test
    fun addPaymentReducesRemaining() = runTest {
        repo.upsert(debt("d1"))
        assertTrue(repo.addPayment(DebtId("d1"), pay("p1", 300)).isSuccess)
        assertEquals(Money(700), repo.getById(DebtId("d1")).getOrNull()?.remaining)
    }

    @Test
    fun samePaymentIdIsAppliedOnlyOnce() = runTest {
        repo.upsert(debt("d1"))
        assertTrue(repo.addPayment(DebtId("d1"), pay("p1", 300)).isSuccess)
        assertTrue(repo.addPayment(DebtId("d1"), pay("p1", 300)).isSuccess)
        assertEquals(1, dao.paymentRows.size)
        assertEquals(Money(700), repo.getById(DebtId("d1")).getOrNull()?.remaining)
    }

    @Test
    fun overpaymentIsValidationFailureAndStoresNothing() = runTest {
        repo.upsert(debt("d1", p = listOf(pay("p1", 400))))
        val failure = assertIs<AppResult.Failure>(repo.addPayment(DebtId("d1"), pay("p2", 700)))
        assertIs<AppError.Validation>(failure.error)
        assertEquals(listOf("p1"), dao.paymentRows.keys.toList())
    }

    @Test
    fun exactRemainingSettlesTheDebt() = runTest {
        repo.upsert(debt("d1", p = listOf(pay("p1", 400))))
        assertTrue(repo.addPayment(DebtId("d1"), pay("p2", 600)).isSuccess)
        assertTrue(repo.getById(DebtId("d1")).getOrNull()?.isSettled == true)
    }

    @Test
    fun addPaymentToMissingDebtIsNotFound() = runTest {
        val failure = assertIs<AppResult.Failure>(repo.addPayment(DebtId("nope"), pay("p1", 10)))
        assertIs<AppError.NotFound>(failure.error)
    }

    @Test
    fun deleteRemovesDebtAndItsPayments() = runTest {
        repo.upsert(debt("d1", p = listOf(pay("p1", 100))))
        assertTrue(repo.delete(DebtId("d1")).isSuccess)
        assertTrue(dao.debtRows.isEmpty() && dao.paymentRows.isEmpty())
    }

    @Test
    fun multiRowWritesRunInsideATransaction() = runTest {
        repo.upsert(debt("d1"))
        repo.addPayment(DebtId("d1"), pay("p1", 10))
        repo.delete(DebtId("d1"))
        assertEquals(3, tx.calls)
    }

    @Test
    fun storageErrorBecomesFailureWithoutLeakingDetails() = runTest {
        dao.failWith = IllegalStateException("card 6037-1234 amount 5000")
        val failure = assertIs<AppResult.Failure>(repo.getAll())
        val error = assertIs<AppError.Storage>(failure.error)
        assertTrue("6037" !in error.message && "5000" !in error.message)
        assertIs<AppResult.Failure>(repo.upsert(debt()))
        assertIs<AppResult.Failure>(repo.addPayment(DebtId("d1"), pay("p1", 10)))
    }
}
