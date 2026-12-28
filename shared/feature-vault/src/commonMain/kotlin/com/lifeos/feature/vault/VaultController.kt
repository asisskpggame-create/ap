package com.lifeos.feature.vault

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.VaultNote
import com.lifeos.core.domain.model.VaultNoteId
import com.lifeos.core.domain.repository.VaultNoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface VaultSaveResult {
    data object Saved : VaultSaveResult
    data class Invalid(val errors: Set<VaultNoteFormError>) : VaultSaveResult
    data class Failed(val error: AppError) : VaultSaveResult
}

/**
 * State holder of the vault (P5-2m): the only place that ties the lock, the device authentication and the repository
 * together. Plain class like `FinanceHomeViewModel` (no lifecycle ViewModel, no own scope, injected clock).
 *
 * Rules:
 * - Starts LOCKED. The repository is not touched until [unlock] succeeded; every later call re-checks the session first.
 * - An expired session locks AND clears [state] (no decrypted title stays in memory on the locked screen).
 * - The session is re-checked after each repository read too, so a read that finishes after the timeout is discarded.
 * - The UI layer must call [checkAutoLock] when the app comes back to the foreground, and [onActivity] on touches and
 *   key presses. The timer is `VaultAutoLockEffect` + [millisUntilLock] (P5-2e); the foreground check is the app's job
 *   (PROGRESS D-36) because a sleeping timer is not a guarantee.
 */
class VaultController(
    private val repository: VaultNoteRepository,
    private val unlockVault: UnlockVault,
    private val policy: VaultLockPolicy,
    private val now: () -> Long,
) {
    private val lock = MutableStateFlow<VaultLockState>(VaultLockState.Locked)
    private val mutableState = MutableStateFlow<VaultUiState>(VaultUiState.Locked)
    val state: StateFlow<VaultUiState> = mutableState.asStateFlow()

    /** Locks immediately and drops every decrypted title from [state]. */
    fun lockNow() {
        lock.value = VaultLockState.Locked
        mutableState.value = VaultUiState.Locked
    }

    /** True while the session is live. An expired session is locked (and cleared) here. Does not extend the session. */
    fun checkAutoLock(): Boolean {
        if (lock.value.isUnlocked(now(), policy)) return true
        lockNow()
        return false
    }

    /**
     * Milliseconds until the live session expires (always > 0), or null when locked or already expired. Pure read: it
     * does not lock, clear [state] or extend the session. The UI sleeps this long, then calls [checkAutoLock].
     */
    fun millisUntilLock(): Long? {
        val session = lock.value as? VaultLockState.Unlocked ?: return null
        val t = now()
        if (!session.isUnlocked(t, policy)) return null
        return policy.autoLockAfterMillis - (t - session.lastActiveAtEpochMillis) // 0 <= idle < timeout, so no overflow
    }

    /** A touch/keypress: restarts the idle timer of a live session. Never unlocks. Returns false when locked. */
    fun onActivity(): Boolean {
        if (!checkAutoLock()) return false
        lock.value = lock.value.afterActivity(now(), policy)
        return true
    }

    suspend fun unlock(): UnlockResult {
        val result = unlockVault(now)
        if (result is UnlockResult.Unlocked) {
            lock.value = result.state
            refresh()
        }
        return result
    }

    suspend fun refresh() {
        if (!onActivity()) return
        val notes = repository.getAll()
        if (!checkAutoLock()) return // the timeout passed during the read
        mutableState.value = buildVaultUiState(lock.value, now(), policy, notes)
    }

    /** Opens one note (plaintext) for the detail/edit screen. Locked ⇒ failure and the repository is not called. */
    suspend fun open(id: VaultNoteId): AppResult<VaultNote> {
        if (!onActivity()) return locked()
        val note = repository.getById(id)
        return if (checkAutoLock()) note else locked() // never hand out plaintext after the session ended
    }

    suspend fun save(input: VaultNoteFormInput, existing: VaultNote?, newId: VaultNoteId): VaultSaveResult {
        if (!onActivity()) return VaultSaveResult.Failed(locked().error)
        val note = when (val form = validateVaultNoteForm(input, newId, existing, now())) {
            is VaultNoteFormResult.Invalid -> return VaultSaveResult.Invalid(form.errors)
            is VaultNoteFormResult.Valid -> form.note
        }
        return when (val saved = repository.upsert(note)) {
            is AppResult.Failure -> VaultSaveResult.Failed(saved.error)
            is AppResult.Success -> { refresh(); VaultSaveResult.Saved }
        }
    }

    suspend fun delete(id: VaultNoteId): AppResult<Unit> {
        if (!onActivity()) return locked()
        val result = repository.delete(id)
        if (result.isSuccess) refresh()
        return result
    }

    private fun locked(): AppResult.Failure = AppResult.Failure(AppError.Validation("Vault is locked"))
}
