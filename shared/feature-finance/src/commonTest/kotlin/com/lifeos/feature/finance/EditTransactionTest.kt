package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.finance.DateRange
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.model.Expense
import com.lifeos.core.domain.model.IdempotencyKey
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.model.TransactionSource
import com.lifeos.core.domain.repository.TransactionRepository
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

private class RecordingRepo(var fail: Boolean = false) : TransactionRepository {
    val updated = mutableListOf<Transaction>(); val deleted = mutableListOf<TransactionId>()
    override suspend fun getAll(): AppResult<List<Transaction>> = AppResult.Success(emptyList())
    override suspend fun getInRange(range: DateRange): AppResult<List<Transaction>> = AppResult.Success(emptyList())
    override suspend fun add(transaction: Transaction): AppResult<Boolean> = AppResult.Success(true)
    override suspend fun update(transaction: Transaction): AppResult<Unit> =
        if (fail) AppResult.Failure(AppError.Storage("x")) else { updated += transaction; AppResult.Success(Unit) }
    override suspend fun delete(id: TransactionId): AppResult<Unit> { deleted += id; return AppResult.Success(Unit) }
}

class EditTransactionTest {
    private val key = IdempotencyKey("a".repeat(64))
    private val a = AccountId("a")
    private val day = LocalDate(2026, 12, 19)
    private val original = Expense(
        TransactionId("t1"), day, Money.of(100, MoneyUnit.TOMAN), a, "x", "food", "n",
        TransactionSource.SMS, key,
    )

    @Test fun toInputRoundTripsWholeTomanAmounts() {
        val input = original.toInput()
        assertEquals("100", input.amountText)
        assertEquals(TransactionKind.EXPENSE, input.kind)
        assertEquals("food", input.category)
    }

    @Test fun nonWholeTomanAmountRoundTripsWithoutRounding() {
        val input = original.copy(amount = Money(5)).toInput()
        assertEquals("0.5", input.amountText)
        assertEquals(Money(5), Money.parse(input.amountText, com.lifeos.core.common.money.MoneyUnit.TOMAN))
    }

    @Test fun editKeepsIdSourceAndKey() = runTest {
        val repo = RecordingRepo()
        val result = editTransaction(repo, original, original.toInput().copy(amountText = "250"))
        assertEquals(EditTransactionResult.Saved, result)
        val saved = assertIs<Expense>(repo.updated.single())
        assertEquals(original.id, saved.id)
        assertEquals(TransactionSource.SMS, saved.source)
        assertEquals(key, saved.idempotencyKey)
        assertEquals(2_500L, saved.amount.amountMinor)
    }

    @Test fun invalidEditDoesNotTouchRepository() = runTest {
        val repo = RecordingRepo()
        val result = editTransaction(repo, original, original.toInput().copy(amountText = "abc"))
        assertEquals(EditTransactionResult.Invalid(mapOf(TransactionField.AMOUNT to FieldError.INVALID_AMOUNT)), result)
        assertEquals(0, repo.updated.size)
    }

    @Test fun storageFailureIsReported() = runTest {
        assertIs<EditTransactionResult.Failed>(editTransaction(RecordingRepo(fail = true), original, original.toInput()))
    }

    @Test fun deleteNeedsConfirmation() = runTest {
        val repo = RecordingRepo()
        assertIs<AppResult.Failure>(deleteTransaction(repo, original.id, confirmed = false))
        assertEquals(0, repo.deleted.size)
        assertIs<AppResult.Success<Unit>>(deleteTransaction(repo, original.id, confirmed = true))
        assertEquals(listOf(original.id), repo.deleted)
    }
}
