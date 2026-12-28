package com.lifeos.core.domain.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Debt
import com.lifeos.core.domain.model.DebtId
import com.lifeos.core.domain.model.DebtPayment

interface DebtRepository {
    suspend fun getAll(): AppResult<List<Debt>>
    suspend fun getById(id: DebtId): AppResult<Debt>
    suspend fun upsert(debt: Debt): AppResult<Unit>

    /** A payment id that already exists is not applied twice. Overpayment is a Validation failure. */
    suspend fun addPayment(debtId: DebtId, payment: DebtPayment): AppResult<Unit>
    suspend fun delete(id: DebtId): AppResult<Unit>
}
