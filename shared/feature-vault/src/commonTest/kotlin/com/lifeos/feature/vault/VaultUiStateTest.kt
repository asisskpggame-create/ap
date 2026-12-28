package com.lifeos.feature.vault

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.VaultNote
import com.lifeos.core.domain.model.VaultNoteId
import kotlin.test.Test
import kotlin.test.assertEquals

class VaultUiStateTest {
    private val policy = VaultLockPolicy(1_000)
    private val live = VaultLockState.Unlocked(0)
    private fun note(id: String, title: String, updated: Long) = VaultNote(VaultNoteId(id), title, "body of $id", 0, updated)
    private val notes = AppResult.Success(listOf(note("b", "دوم", 20), note("a", "اول", 10)))

    @Test
    fun lockedIgnoresTheNotesCompletely() {
        assertEquals(VaultUiState.Locked, buildVaultUiState(VaultLockState.Locked, 5, policy, notes))
        assertEquals(VaultUiState.Locked, buildVaultUiState(VaultLockState.Locked, 5, policy, AppResult.Failure(AppError.Storage("x"))))
    }

    @Test
    fun anExpiredSessionIsLockedEvenIfTheStateSaysUnlocked() {
        assertEquals(VaultUiState.Locked, buildVaultUiState(live, 1_000, policy, notes))
    }

    @Test
    fun unlockedListShowsTitlesInTheGivenOrderAndNoBody() {
        val state = buildVaultUiState(live, 500, policy, notes)
        assertEquals(
            VaultUiState.Ready(listOf(VaultListItem(VaultNoteId("b"), "دوم", 20), VaultListItem(VaultNoteId("a"), "اول", 10))),
            state,
        )
    }

    @Test
    fun noNotesIsEmptyNotLockedAndNotAnError() {
        assertEquals(VaultUiState.Empty, buildVaultUiState(live, 500, policy, AppResult.Success(emptyList())))
    }

    @Test
    fun repositoryFailureIsShownAsFailedWhenUnlocked() {
        val error = AppError.Storage("Vault record cannot be read")
        assertEquals(VaultUiState.Failed(error), buildVaultUiState(live, 500, policy, AppResult.Failure(error)))
    }
}
