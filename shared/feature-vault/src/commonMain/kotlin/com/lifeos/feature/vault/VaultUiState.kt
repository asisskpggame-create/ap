package com.lifeos.feature.vault

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.VaultNote
import com.lifeos.core.domain.model.VaultNoteId

/** One row of the vault list: the TITLE only. The body is never part of the list state. */
data class VaultListItem(val id: VaultNoteId, val title: String, val updatedAtEpochMillis: Long)

sealed interface VaultUiState {
    /** Nothing readable: no titles, no counts. */
    data object Locked : VaultUiState
    /** Unlocked and there are no notes (not an error, not "locked"). */
    data object Empty : VaultUiState
    data class Ready(val items: List<VaultListItem>) : VaultUiState
    /** [error] has a fixed message with no note content (see `VaultNoteRepositoryImpl`). */
    data class Failed(val error: AppError) : VaultUiState
}

/**
 * P5-2k. Pure. The lock decides FIRST: if the session is not live, [notes] is ignored completely, so decrypted text
 * can never appear on a locked screen even if a caller loaded it by mistake. The order of [notes] is kept (the
 * repository returns newest edited first).
 */
fun buildVaultUiState(
    lock: VaultLockState,
    nowEpochMillis: Long,
    policy: VaultLockPolicy,
    notes: AppResult<List<VaultNote>>,
): VaultUiState {
    if (!lock.isUnlocked(nowEpochMillis, policy)) return VaultUiState.Locked
    return when (notes) {
        is AppResult.Failure -> VaultUiState.Failed(notes.error)
        is AppResult.Success ->
            if (notes.value.isEmpty()) VaultUiState.Empty
            else VaultUiState.Ready(notes.value.map { VaultListItem(it.id, it.title, it.updatedAtEpochMillis) })
    }
}
