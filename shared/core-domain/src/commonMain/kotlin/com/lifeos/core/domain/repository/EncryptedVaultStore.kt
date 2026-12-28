package com.lifeos.core.domain.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.VaultNoteId

/**
 * One stored vault note: ONLY encrypted strings (`vault:v1:…`) plus times. The strings are opaque here; whoever
 * holds the cipher (feature-vault) is the only one who can read them.
 */
data class EncryptedVaultRecord(
    val id: VaultNoteId,
    val encryptedTitle: String,
    val encryptedBody: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

/**
 * Persistence port for encrypted vault rows (P5-2f; PROGRESS D-29). It exists so the Room implementation (core-data)
 * and the cipher (feature-vault) never depend on each other: both only know core-domain.
 *
 * - [getAll]: newest edited first.
 * - [getById]: a missing row is `AppError.NotFound`.
 * - [upsert]: insert or replace by id.
 * - [delete]: deleting a missing row succeeds.
 */
interface EncryptedVaultStore {
    suspend fun getAll(): AppResult<List<EncryptedVaultRecord>>
    suspend fun getById(id: VaultNoteId): AppResult<EncryptedVaultRecord>
    suspend fun upsert(record: EncryptedVaultRecord): AppResult<Unit>
    suspend fun delete(id: VaultNoteId): AppResult<Unit>
}
