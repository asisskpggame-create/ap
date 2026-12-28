package com.lifeos.core.domain.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.Account
import com.lifeos.core.domain.model.AccountId

/** The only door to account data (ROADMAP §3 ✅4). Implemented in core-data (P1-5c); the UI never sees a DAO. */
interface AccountRepository {
    suspend fun getAll(): AppResult<List<Account>>
    suspend fun getById(id: AccountId): AppResult<Account>
    suspend fun upsert(account: Account): AppResult<Unit>
}
