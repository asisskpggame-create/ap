package com.lifeos.feature.vault

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.VaultNote
import com.lifeos.core.domain.model.VaultNoteId
import com.lifeos.core.domain.repository.EncryptedVaultRecord
import com.lifeos.core.domain.repository.EncryptedVaultStore
import com.lifeos.core.domain.repository.VaultNoteRepository

/**
 * AES-GCM associated data (see [VaultCipher], PROGRESS D-34). Bound to the note id, so a ciphertext cannot be decrypted
 * as the other column (title vs body) NOR as another note: copying a row's encrypted columns under a different id
 * (someone with write access to the DB file) makes decryption fail instead of showing note A's text as note B.
 * Changing these strings makes every previously stored note unreadable, so they must not change after real notes exist.
 */
object VaultPurpose {
    fun title(id: VaultNoteId): String = "vault.title:${id.value}"
    fun body(id: VaultNoteId): String = "vault.body:${id.value}"
}

/**
 * P5-2h. Encrypts on the way in and decrypts on the way out; plaintext never reaches [store].
 * Any decrypt problem (tampered row, lost key, swapped columns, a row that breaks the note rules) is a fixed-message
 * `AppError.Storage`: no row content in the message, and one bad row fails the whole list (PROGRESS D-30).
 */
class VaultNoteRepositoryImpl(
    private val store: EncryptedVaultStore,
    private val cipher: VaultCipher,
) : VaultNoteRepository {

    override suspend fun getAll(): AppResult<List<VaultNote>> {
        val rows = when (val result = store.getAll()) {
            is AppResult.Failure -> return result
            is AppResult.Success -> result.value
        }
        val notes = ArrayList<VaultNote>(rows.size)
        for (row in rows) {
            when (val note = decrypt(row)) {
                is AppResult.Failure -> return note
                is AppResult.Success -> notes.add(note.value)
            }
        }
        return AppResult.Success(notes)
    }

    override suspend fun getById(id: VaultNoteId): AppResult<VaultNote> =
        when (val row = store.getById(id)) {
            is AppResult.Failure -> row
            is AppResult.Success -> decrypt(row.value)
        }

    override suspend fun upsert(note: VaultNote): AppResult<Unit> {
        val title = when (val r = cipher.encrypt(note.title, VaultPurpose.title(note.id))) {
            is AppResult.Failure -> return r
            is AppResult.Success -> r.value
        }
        val body = when (val r = cipher.encrypt(note.body, VaultPurpose.body(note.id))) {
            is AppResult.Failure -> return r
            is AppResult.Success -> r.value
        }
        return store.upsert(EncryptedVaultRecord(note.id, title, body, note.createdAtEpochMillis, note.updatedAtEpochMillis))
    }

    override suspend fun delete(id: VaultNoteId): AppResult<Unit> = store.delete(id)

    private fun decrypt(row: EncryptedVaultRecord): AppResult<VaultNote> {
        val title = (cipher.decrypt(row.encryptedTitle, VaultPurpose.title(row.id)) as? AppResult.Success)?.value ?: return undecryptable()
        val body = (cipher.decrypt(row.encryptedBody, VaultPurpose.body(row.id)) as? AppResult.Success)?.value ?: return undecryptable()
        return try {
            AppResult.Success(VaultNote(row.id, title, body, row.createdAtEpochMillis, row.updatedAtEpochMillis))
        } catch (e: IllegalArgumentException) {
            undecryptable() // decrypted fine but breaks the note rules (blank title, updatedAt < createdAt)
        }
    }

    private fun undecryptable(): AppResult.Failure = AppResult.Failure(AppError.Storage("Vault record cannot be read"))
}
