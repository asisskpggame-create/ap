package com.lifeos.feature.vault

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.VaultNote
import com.lifeos.core.domain.model.VaultNoteId
import com.lifeos.core.domain.repository.VaultNoteRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private class CountingRepository : VaultNoteRepository {
    val notes = linkedMapOf<String, VaultNote>()
    var calls = 0
    var duringGetAll: () -> Unit = {}
    override suspend fun getAll(): AppResult<List<VaultNote>> {
        calls++; duringGetAll()
        return AppResult.Success(notes.values.sortedByDescending { it.updatedAtEpochMillis })
    }
    override suspend fun getById(id: VaultNoteId): AppResult<VaultNote> {
        calls++
        return notes[id.value]?.let { AppResult.Success(it) } ?: AppResult.Failure(AppError.NotFound("Vault note not found"))
    }
    override suspend fun upsert(note: VaultNote): AppResult<Unit> { calls++; notes[note.id.value] = note; return AppResult.Success(Unit) }
    override suspend fun delete(id: VaultNoteId): AppResult<Unit> { calls++; notes.remove(id.value); return AppResult.Success(Unit) }
}

private class FixedAuthenticator(var result: DeviceAuthResult) : DeviceAuthenticator {
    override suspend fun authenticate(): DeviceAuthResult = result
}

class VaultControllerTest {
    private val repo = CountingRepository()
    private val auth = FixedAuthenticator(DeviceAuthResult.Success)
    private var clock = 0L
    private val timeout = 1_000L
    private val controller = VaultController(repo, UnlockVault(auth), VaultLockPolicy(timeout)) { clock }
    private fun note(id: String, title: String, updated: Long = 1) = VaultNote(VaultNoteId(id), title, "secret body $id", 0, updated)

    @Test
    fun startsLockedAndRefreshNeverTouchesTheRepository() = runTest {
        controller.refresh()
        assertEquals(VaultUiState.Locked, controller.state.value)
        assertEquals(0, repo.calls)
    }

    @Test
    fun unlockLoadsTitlesOnly() = runTest {
        repo.notes["a"] = note("a", "اول")
        assertIs<UnlockResult.Unlocked>(controller.unlock())
        assertEquals(VaultUiState.Ready(listOf(VaultListItem(VaultNoteId("a"), "اول", 1))), controller.state.value)
    }

    @Test
    fun unlockedWithNoNotesIsEmpty() = runTest {
        controller.unlock()
        assertEquals(VaultUiState.Empty, controller.state.value)
    }

    @Test
    fun deniedUnlockStaysLockedAndNeverReadsNotes() = runTest {
        for (reason in UnlockDenial.entries) {
            auth.result = DeviceAuthResult.Denied(reason)
            assertEquals(UnlockResult.Denied(reason), controller.unlock())
            assertEquals(VaultUiState.Locked, controller.state.value)
        }
        assertEquals(0, repo.calls)
    }

    @Test
    fun autoLockClearsTheListAndBlocksReads() = runTest {
        repo.notes["a"] = note("a", "اول")
        controller.unlock()
        val callsBefore = repo.calls
        clock = timeout // exactly the timeout
        assertTrue(!controller.checkAutoLock())
        assertEquals(VaultUiState.Locked, controller.state.value)
        assertIs<AppResult.Failure>(controller.open(VaultNoteId("a")))
        assertEquals(callsBefore, repo.calls)
    }

    @Test
    fun activityKeepsTheSessionAliveAndNeverUnlocks() = runTest {
        controller.unlock()                    // t = 0
        clock = 900; assertTrue(controller.onActivity())
        clock = 1_800; assertTrue(controller.checkAutoLock()) // 900 ms idle
        clock = 1_900; assertTrue(!controller.checkAutoLock()) // 1000 ms idle
        clock = 1_950; assertTrue(!controller.onActivity())
        assertEquals(VaultUiState.Locked, controller.state.value)
    }

    @Test
    fun readFinishingAfterTheTimeoutIsDiscarded() = runTest {
        repo.notes["a"] = note("a", "اول")
        controller.unlock()
        repo.duringGetAll = { clock += timeout }
        controller.refresh()
        assertEquals(VaultUiState.Locked, controller.state.value)
    }

    @Test
    fun saveWhileLockedStoresNothing() = runTest {
        val result = controller.save(VaultNoteFormInput("t", "b"), null, VaultNoteId("n"))
        assertIs<VaultSaveResult.Failed>(result)
        assertEquals(0, repo.calls)
    }

    @Test
    fun saveValidNoteEncryptsViaRepositoryAndRefreshesTheList() = runTest {
        controller.unlock()
        clock = 10
        assertEquals(VaultSaveResult.Saved, controller.save(VaultNoteFormInput(" عنوان ", "متن"), null, VaultNoteId("n")))
        assertEquals(note("n", "x").copy(title = "عنوان", body = "متن", createdAtEpochMillis = 10, updatedAtEpochMillis = 10), repo.notes["n"])
        assertEquals(VaultUiState.Ready(listOf(VaultListItem(VaultNoteId("n"), "عنوان", 10))), controller.state.value)
    }

    @Test
    fun invalidFormStoresNothing() = runTest {
        controller.unlock()
        val before = repo.calls
        assertEquals(
            VaultSaveResult.Invalid(setOf(VaultNoteFormError.TITLE_REQUIRED)),
            controller.save(VaultNoteFormInput("  ", "b"), null, VaultNoteId("n")),
        )
        assertEquals(before, repo.calls)
    }

    @Test
    fun deleteRemovesAndRefreshes() = runTest {
        repo.notes["a"] = note("a", "اول"); repo.notes["b"] = note("b", "دوم", 2)
        controller.unlock()
        assertTrue(controller.delete(VaultNoteId("b")).isSuccess)
        assertEquals(VaultUiState.Ready(listOf(VaultListItem(VaultNoteId("a"), "اول", 1))), controller.state.value)
    }

    @Test
    fun lockNowDropsEveryTitle() = runTest {
        repo.notes["a"] = note("a", "اول")
        controller.unlock()
        controller.lockNow()
        assertEquals(VaultUiState.Locked, controller.state.value)
        assertIs<AppResult.Failure>(controller.open(VaultNoteId("a")))
    }

    @Test
    fun openReturnsThePlaintextNoteWhileUnlocked() = runTest {
        repo.notes["a"] = note("a", "اول")
        controller.unlock()
        assertEquals(repo.notes["a"], controller.open(VaultNoteId("a")).getOrNull())
    }

    @Test
    fun millisUntilLockCountsDownAndNeverChangesTheSession() = runTest {
        assertEquals(null, controller.millisUntilLock())           // starts locked
        controller.unlock()                                        // t = 0
        assertEquals(1_000L, controller.millisUntilLock())
        clock = 400; assertEquals(600L, controller.millisUntilLock())
        assertEquals(600L, controller.millisUntilLock())           // asking does not extend the session
        assertTrue(controller.onActivity())                        // idle timer restarts at 400
        clock = 500; assertEquals(900L, controller.millisUntilLock())
        clock = 1_400                                              // exactly the timeout since 400
        assertEquals(null, controller.millisUntilLock())
        assertEquals(VaultUiState.Empty, controller.state.value)   // reading did not lock anything
        assertTrue(!controller.checkAutoLock())                    // only checkAutoLock locks
        assertEquals(VaultUiState.Locked, controller.state.value)
    }
}
