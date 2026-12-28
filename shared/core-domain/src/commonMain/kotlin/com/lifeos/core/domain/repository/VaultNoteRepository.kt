package com.lifeos.core.domain.repository

import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.VaultNote
import com.lifeos.core.domain.model.VaultNoteId

/**
 * PLAINTEXT view of the vault (P5-2f). Everything returned here is readable text, so callers may use it ONLY while
 * the vault is unlocked; the lock gate lives in the vault controller, not here. Implementations must encrypt before
 * anything reaches storage (the real one is `VaultNoteRepositoryImpl` in feature-vault).
 *
 * - [getAll]: newest edited first. If any stored note cannot be decrypted the whole call fails (never a silently
 *   shorter list; see PROGRESS D-30).
 * - [delete]: deleting a note that does not exist succeeds.
 */
interface VaultNoteRepository {
    suspend fun getAll(): AppResult<List<VaultNote>>
    suspend fun getById(id: VaultNoteId): AppResult<VaultNote>
    suspend fun upsert(note: VaultNote): AppResult<Unit>
    suspend fun delete(id: VaultNoteId): AppResult<Unit>
}
