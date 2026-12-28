package com.lifeos.core.domain.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.finance.DateRange
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId

interface TransactionRepository {
    suspend fun getAll(): AppResult<List<Transaction>>
    suspend fun getInRange(range: DateRange): AppResult<List<Transaction>>

    /** Returns true if stored, false if ignored because the same idempotencyKey already exists (P1-4). */
    suspend fun add(transaction: Transaction): AppResult<Boolean>
    suspend fun update(transaction: Transaction): AppResult<Unit>
    suspend fun delete(id: TransactionId): AppResult<Unit>
}
