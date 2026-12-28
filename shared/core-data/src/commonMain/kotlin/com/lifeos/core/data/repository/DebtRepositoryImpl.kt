package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.dao.DebtDao
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.data.entity.toPaymentEntities
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtPayment
import com.lifeos.core.domain.repository.DebtRepository

class DebtRepositoryImpl(
    private val dao: DebtDao,
    private val transactions: TransactionRunner,
) : DebtRepository {

    override suspend fun getAll(): AppResult<List<Debt>> = storageCall {
        val paymentsByDebt = dao.getAllPayments().groupBy { it.debtId }
        dao.getAll().map { it.toDomain(paymentsByDebt[it.id].orEmpty()) }
    }

    override suspend fun getById(id: DebtId): AppResult<Debt> {
        val result = storageCall { dao.getById(id.value)?.let { it.toDomain(dao.getPaymentsOf(it.id)) } }
        return when (result) {
            is AppResult.Failure -> result
            is AppResult.Success -> result.value
                ?.let { AppResult.Success(it) }
                ?: AppResult.Failure(AppError.NotFound("Debt not found"))
        }
    }

    /** Header and payments are replaced together in one transaction. */
    override suspend fun upsert(debt: Debt): AppResult<Unit> = storageCall {
        val entity = debt.toEntity()
        val paymentRows = debt.toPaymentEntities()
        transactions.execute {
            if (dao.getById(entity.id) == null) dao.insert(entity) else dao.update(entity)
            dao.deletePaymentsOf(entity.id)
            if (paymentRows.isNotEmpty()) dao.insertPayments(paymentRows)
        }
    }

    /** Same payment id again = already applied (no-op success). More than `remaining` = Validation failure. */
    override suspend fun addPayment(debtId: DebtId, payment: DebtPayment): AppResult<Unit> {
        var rejection: AppError? = null
        val stored = storageCall {
            transactions.execute {
                val row = dao.getById(debtId.value)
                if (row == null) {
                    rejection = AppError.NotFound("Debt not found")
                    return@execute
                }
                val debt = row.toDomain(dao.getPaymentsOf(row.id))
                when {
                    debt.payments.any { it.id == payment.id } -> Unit
                    payment.amount > debt.remaining ->
                        rejection = AppError.Validation("Payment exceeds the remaining debt")
                    else -> {
                        val newRow = debt.copy(payments = debt.payments + payment).toPaymentEntities().last()
                        dao.insertPayments(listOf(newRow))
                    }
                }
            }
        }
        val rejected = rejection
        return when {
            stored is AppResult.Failure -> stored
            rejected != null -> AppResult.Failure(rejected)
            else -> AppResult.Success(Unit)
        }
    }

    override suspend fun delete(id: DebtId): AppResult<Unit> = storageCall {
        transactions.execute {
            dao.deletePaymentsOf(id.value)
            dao.delete(id.value)
        }
    }
}
