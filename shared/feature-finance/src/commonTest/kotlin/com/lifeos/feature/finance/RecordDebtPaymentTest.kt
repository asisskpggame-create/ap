package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtKind
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import com.lifeos.core.domain.repository.DebtRepository
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** In-memory repository with the documented semantics: duplicate payment id is not applied twice; overpay is Validation. */
private class InMemoryDebts(var debt: Debt?, var failAdd: Boolean = false) : DebtRepository {
    var addCalls = 0
    override suspend fun getAll(): AppResult<List<Debt>> = AppResult.Success(listOfNotNull(debt))
    override suspend fun getById(id: DebtId): AppResult<Debt> =
        debt?.takeIf { it.id == id }?.let { AppResult.Success(it) } ?: AppResult.Failure(AppError.NotFound("debt"))
    override suspend fun upsert(debt: Debt): AppResult<Unit> { this.debt = debt; return AppResult.Success(Unit) }
    override suspend fun addPayment(debtId: DebtId, payment: DebtPayment): AppResult<Unit> {
        addCalls++
        if (failAdd) return AppResult.Failure(AppError.Storage("disk"))
        val current = debt ?: return AppResult.Failure(AppError.NotFound("debt"))
        if (current.payments.any { it.id == payment.id }) return AppResult.Success(Unit)
        debt = current.copy(payments = current.payments + payment)
        return AppResult.Success(Unit)
    }
    override suspend fun delete(id: DebtId): AppResult<Unit> { debt = null; return AppResult.Success(Unit) }
}

class RecordDebtPaymentTest {
    private val id = DebtId("d1")
    private val day = LocalDate(2026, 12, 19)
    private fun toman(v: Long) = Money.of(v, MoneyUnit.TOMAN)
    private fun debt(total: Long = 1_000, paid: Long = 0) = Debt(
        id, "وام", DebtKind.OWED_BY_ME, "علی", toman(total),
        payments = if (paid > 0) listOf(DebtPayment(DebtPaymentId("old"), day, toman(paid))) else emptyList(),
    )

    private suspend fun pay(repo: InMemoryDebts, text: String, pid: String = "p1") =
        RecordDebtPayment(repo)(id, text, day, DebtPaymentId(pid))

    @Test fun partialPaymentReducesRemaining() = runTest {
        val repo = InMemoryDebts(debt())
        assertEquals(RecordPaymentResult.Recorded, pay(repo, "300"))
        assertEquals(toman(700), repo.debt!!.remaining)
    }

    @Test fun samePaymentIdSubmittedTwiceIsAppliedOnce() = runTest {
        val repo = InMemoryDebts(debt())
        assertEquals(RecordPaymentResult.Recorded, pay(repo, "300", "same"))
        assertEquals(RecordPaymentResult.Recorded, pay(repo, "300", "same"))
        assertEquals(toman(700), repo.debt!!.remaining)
        assertEquals(1, repo.addCalls)
    }

    @Test fun overpaymentIsRejectedAndNothingChanges() = runTest {
        val repo = InMemoryDebts(debt(total = 1_000, paid = 400))
        assertEquals(RecordPaymentResult.Rejected(PaymentError.EXCEEDS_REMAINING), pay(repo, "601"))
        assertEquals(toman(600), repo.debt!!.remaining)
        assertEquals(0, repo.addCalls)
    }

    @Test fun payingExactlyTheRemainderSettles() = runTest {
        val repo = InMemoryDebts(debt(total = 1_000, paid = 400))
        assertEquals(RecordPaymentResult.Recorded, pay(repo, "600"))
        assertEquals(true, repo.debt!!.isSettled)
    }

    @Test fun settledDebtRejectsAnotherPayment() = runTest {
        val repo = InMemoryDebts(debt(total = 1_000, paid = 1_000))
        assertEquals(RecordPaymentResult.Rejected(PaymentError.ALREADY_SETTLED), pay(repo, "1"))
    }

    @Test fun blankAndBadAmountsAreRejectedNotZero() = runTest {
        val repo = InMemoryDebts(debt())
        assertEquals(RecordPaymentResult.Rejected(PaymentError.REQUIRED), pay(repo, " "))
        for (bad in listOf("0", "-1", "abc", "0.05")) {
            assertEquals(RecordPaymentResult.Rejected(PaymentError.INVALID_AMOUNT), pay(repo, bad), "text=$bad")
        }
        assertEquals(0, repo.addCalls)
    }

    @Test fun missingDebtIsFailedNotFound() = runTest {
        val result = pay(InMemoryDebts(null), "10")
        assertEquals(RecordPaymentResult.Failed(AppError.NotFound("debt")), result)
    }

    @Test fun storageFailureIsReported() = runTest {
        val result = pay(InMemoryDebts(debt(), failAdd = true), "10")
        assertIs<RecordPaymentResult.Failed>(result)
    }
}
