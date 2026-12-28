package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.dao.VaultNoteDao
import com.lifeos.core.data.entity.VaultNoteEntity
import com.lifeos.core.domain.model.VaultNoteId
import com.lifeos.core.domain.repository.EncryptedVaultRecord
import com.lifeos.core.domain.repository.EncryptedVaultStore

/**
 * Room-backed [EncryptedVaultStore] (P5-2g). It never sees plaintext: the strings in and out are opaque ciphertext.
 * A damaged row (for example a blank id) becomes `AppError.Storage`, not a crash ([storageCall]).
 */
class RoomEncryptedVaultStore(private val dao: VaultNoteDao) : EncryptedVaultStore {
    override suspend fun getAll(): AppResult<List<EncryptedVaultRecord>> =
        storageCall { dao.getAll().map { it.toRecord() } }

    override suspend fun getById(id: VaultNoteId): AppResult<EncryptedVaultRecord> {
        val result = storageCall { dao.getById(id.value)?.toRecord() }
        return when (result) {
            is AppResult.Failure -> result
            is AppResult.Success -> result.value
                ?.let { AppResult.Success(it) }
                ?: AppResult.Failure(AppError.NotFound("Vault note not found"))
        }
    }

    override suspend fun upsert(record: EncryptedVaultRecord): AppResult<Unit> = storageCall {
        val entity = record.toEntity()
        if (dao.getById(entity.id) == null) dao.insert(entity) else dao.update(entity)
    }

    override suspend fun delete(id: VaultNoteId): AppResult<Unit> = storageCall { dao.delete(id.value) }
}

private fun VaultNoteEntity.toRecord() =
    EncryptedVaultRecord(VaultNoteId(id), encryptedTitle, encryptedBody, createdAtEpochMillis, updatedAtEpochMillis)

private fun EncryptedVaultRecord.toEntity() =
    VaultNoteEntity(id.value, encryptedTitle, encryptedBody, createdAtEpochMillis, updatedAtEpochMillis)
