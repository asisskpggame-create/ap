package com.lifeos.feature.finance

import com.lifeos.core.common.money.Money
import com.lifeos.core.common.money.MoneyUnit
import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.model.DebtPaymentId
import com.lifeos.core.domain.repository.DebtRepository
import kotlinx.datetime.LocalDate

/** Why a typed payment was refused. The Persian message is chosen by the UI (P3-3d); no text here. */
enum class PaymentError {
    REQUIRED,
    INVALID_AMOUNT,

    /** Amount is larger than what is still owed (P3-3d). */
    EXCEEDS_REMAINING,

    /** The debt has nothing left to pay. */
    ALREADY_SETTLED,
}

sealed interface RecordPaymentResult {
    /** Stored, or the same [DebtPaymentId] was already stored (a retried/double-tapped submit): either way, applied exactly once. */
    data object Recorded : RecordPaymentResult
    data class Rejected(val error: PaymentError) : RecordPaymentResult
    data class Failed(val error: AppError) : RecordPaymentResult
}

/**
 * P3-3c/3d. Records one partial payment on a debt.
 *
 * - The debt is re-read from the repository, so the check uses the CURRENT remaining amount, not a stale screen value.
 * - The caller creates [paymentId] once when the form opens; submitting twice with the same id never pays twice.
 * - Full settlement is simply a payment equal to `remaining`; `isSettled` is derived by the model (P3-3e).
 * - Only an explicit payment changes a debt (ticking a task does not, ROADMAP P4-4).
 */
class RecordDebtPayment(private val debts: DebtRepository) {

    suspend operator fun invoke(
        debtId: DebtId,
        amountText: String,
        date: LocalDate,
        paymentId: DebtPaymentId,
        unit: MoneyUnit = MoneyUnit.TOMAN,
    ): RecordPaymentResult {
        val debt = when (val loaded = debts.getById(debtId)) {
            is AppResult.Success -> loaded.value
            is AppResult.Failure -> return RecordPaymentResult.Failed(loaded.error)
        }
        if (debt.payments.any { it.id == paymentId }) return RecordPaymentResult.Recorded
        if (debt.isSettled) return RecordPaymentResult.Rejected(PaymentError.ALREADY_SETTLED)
        if (amountText.isBlank()) return RecordPaymentResult.Rejected(PaymentError.REQUIRED)

        val amount: Money = Money.parse(amountText, unit)?.takeIf { it.isPositive }
            ?: return RecordPaymentResult.Rejected(PaymentError.INVALID_AMOUNT)
        if (amount > debt.remaining) return RecordPaymentResult.Rejected(PaymentError.EXCEEDS_REMAINING)

        return when (val stored = debts.addPayment(debtId, DebtPayment(paymentId, date, amount))) {
            is AppResult.Success -> RecordPaymentResult.Recorded
            is AppResult.Failure -> RecordPaymentResult.Failed(stored.error)
        }
    }
}
