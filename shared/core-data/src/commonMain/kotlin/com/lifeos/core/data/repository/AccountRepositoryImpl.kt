package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.dao.AccountDao
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId
import com.lifeos.core.domain.repository.AccountRepository

class AccountRepositoryImpl(private val dao: AccountDao) : AccountRepository {
    override suspend fun getAll(): AppResult<List<Account>> = storageCall { dao.getAll().map { it.toDomain() } }

    override suspend fun getById(id: AccountId): AppResult<Account> {
        val result = storageCall { dao.getById(id.value)?.toDomain() }
        return when (result) {
            is AppResult.Failure -> result
            is AppResult.Success -> result.value
                ?.let { AppResult.Success(it) }
                ?: AppResult.Failure(AppError.NotFound("Account not found"))
        }
    }

    override suspend fun upsert(account: Account): AppResult<Unit> = storageCall {
        val entity = account.toEntity()
        if (dao.getById(entity.id) == null) dao.insert(entity) else dao.update(entity)
    }
}
