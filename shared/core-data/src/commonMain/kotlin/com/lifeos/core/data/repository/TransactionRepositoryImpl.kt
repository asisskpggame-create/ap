package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.dao.TransactionDao
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.domain.finance.DateRange
import com.lifeos.core.domain.model.Transaction
import com.lifeos.core.domain.model.TransactionId
import com.lifeos.core.domain.repository.TransactionRepository

class TransactionRepositoryImpl(private val dao: TransactionDao) : TransactionRepository {
    override suspend fun getAll(): AppResult<List<Transaction>> = storageCall { dao.getAll().map { it.toDomain() } }

    override suspend fun getInRange(range: DateRange): AppResult<List<Transaction>> = storageCall {
        dao.getBetween(range.start.toString(), range.end.toString()).map { it.toDomain() }
    }

    /** true = stored; false = ignored (same idempotencyKey or same id already exists). */
    override suspend fun add(transaction: Transaction): AppResult<Boolean> = storageCall {
        dao.insertIgnore(transaction.toEntity()) != IGNORED
    }

    override suspend fun update(transaction: Transaction): AppResult<Unit> {
        val entity = transaction.toEntity()
        val exists = storageCall { dao.getById(entity.id) != null }
        return when (exists) {
            is AppResult.Failure -> exists
            is AppResult.Success ->
                if (exists.value) storageCall { dao.update(entity) }
                else AppResult.Failure(AppError.NotFound("Transaction not found"))
        }
    }

    override suspend fun delete(id: TransactionId): AppResult<Unit> = storageCall { dao.delete(id.value) }

    private companion object {
        const val IGNORED = -1L
    }
}
