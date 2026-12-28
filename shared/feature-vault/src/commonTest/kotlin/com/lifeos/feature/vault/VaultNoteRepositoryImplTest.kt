package com.lifeos.feature.vault

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.domain.model.VaultNote
import com.lifeos.core.domain.model.VaultNoteId
import com.lifeos.core.domain.repository.EncryptedVaultRecord
import com.lifeos.core.domain.repository.EncryptedVaultStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class FakeEncryptedVaultStore(var failWith: AppError? = null) : EncryptedVaultStore {
    val rows = linkedMapOf<String, EncryptedVaultRecord>()
    private fun failure(): AppResult.Failure? = failWith?.let { AppResult.Failure(it) }

    override suspend fun getAll(): AppResult<List<EncryptedVaultRecord>> = failure()
        ?: AppResult.Success(rows.values.sortedWith(compareByDescending<EncryptedVaultRecord> { it.updatedAtEpochMillis }.thenBy { it.id.value }))
    override suspend fun getById(id: VaultNoteId): AppResult<EncryptedVaultRecord> = failure()
        ?: rows[id.value]?.let { AppResult.Success(it) } ?: AppResult.Failure(AppError.NotFound("Vault note not found"))
    override suspend fun upsert(record: EncryptedVaultRecord): AppResult<Unit> = failure()
        ?: AppResult.Success(Unit).also { rows[record.id.value] = record }
    override suspend fun delete(id: VaultNoteId): AppResult<Unit> = failure()
        ?: AppResult.Success(Unit).also { rows.remove(id.value) }
}

class VaultNoteRepositoryImplTest {
    private val store = FakeEncryptedVaultStore()
    private val cipher = FakeVaultCipher()
    private val repo = VaultNoteRepositoryImpl(store, cipher)
    private fun note(id: String = "n1", title: String = "حساب بانکی", body: String = "رمز: secret-999", updated: Long = 10) =
        VaultNote(VaultNoteId(id), title, body, createdAtEpochMillis = 10, updatedAtEpochMillis = updated)

    private fun encrypt(text: String, purpose: String) = (cipher.encrypt(text, purpose) as AppResult.Success).value

    @Test
    fun storeNeverSeesPlaintext() = runTest {
        assertTrue(repo.upsert(note()).isSuccess)
        val row = store.rows.getValue("n1")
        assertTrue(row.encryptedTitle.startsWith(VaultRecordFormat.PREFIX))
        assertTrue(row.encryptedBody.startsWith(VaultRecordFormat.PREFIX))
        assertFalse(row.encryptedTitle.contains("حساب") || row.encryptedBody.contains("secret"))
    }

    @Test
    fun roundTripKeepsEveryField() = runTest {
        repo.upsert(note())
        assertEquals(note(), repo.getById(VaultNoteId("n1")).getOrNull())
    }

    @Test
    fun upsertTwiceUpdatesTheSameRow() = runTest {
        repo.upsert(note(body = "old"))
        repo.upsert(note(body = "new", updated = 20))
        assertEquals(1, store.rows.size)
        assertEquals("new", repo.getById(VaultNoteId("n1")).getOrNull()?.body)
    }

    @Test
    fun listKeepsTheStoreOrderNewestFirst() = runTest {
        repo.upsert(note("a", updated = 10)); repo.upsert(note("b", updated = 30)); repo.upsert(note("c", updated = 20))
        assertEquals(listOf("b", "c", "a"), repo.getAll().getOrNull()?.map { it.id.value })
    }

    @Test
    fun missingNoteIsNotFoundAndDeleteIsIdempotent() = runTest {
        assertIs<AppError.NotFound>(assertIs<AppResult.Failure>(repo.getById(VaultNoteId("nope"))).error)
        repo.upsert(note())
        assertTrue(repo.delete(VaultNoteId("n1")).isSuccess)
        assertTrue(repo.delete(VaultNoteId("n1")).isSuccess)
        assertEquals(0, store.rows.size)
    }

    @Test
    fun unencryptedRowFailsTheWholeListWithAFixedMessage() = runTest {
        repo.upsert(note("a"))
        store.rows["b"] = EncryptedVaultRecord(VaultNoteId("b"), "plain title", "plain body secret", 1, 1)
        val error = assertIs<AppError.Storage>(assertIs<AppResult.Failure>(repo.getAll()).error)
        assertFalse(error.message.contains("secret") || error.message.contains("plain"))
        assertIs<AppResult.Failure>(repo.getById(VaultNoteId("b")))
    }

    @Test
    fun swappedTitleAndBodyColumnsAreRejected() = runTest {
        repo.upsert(note())
        val row = store.rows.getValue("n1")
        store.rows["n1"] = row.copy(encryptedTitle = row.encryptedBody, encryptedBody = row.encryptedTitle)
        assertIs<AppError.Storage>(assertIs<AppResult.Failure>(repo.getById(VaultNoteId("n1"))).error)
    }

    @Test
    fun encryptedColumnsCopiedUnderAnotherIdAreRejected() = runTest { // D-34
        repo.upsert(note("a", title = "عنوان A", body = "secret-A"))
        repo.upsert(note("b", title = "عنوان B", body = "secret-B"))
        val a = store.rows.getValue("a")
        store.rows["b"] = a.copy(id = VaultNoteId("b")) // A's ciphertext now sits in B's row
        assertIs<AppError.Storage>(assertIs<AppResult.Failure>(repo.getById(VaultNoteId("b"))).error)
        assertEquals("secret-A", repo.getById(VaultNoteId("a")).getOrNull()?.body) // the original is untouched
    }

    @Test
    fun rowThatBreaksTheNoteRulesIsAFailureNotACrash() = runTest {
        store.rows["x"] = EncryptedVaultRecord(
            VaultNoteId("x"), encrypt("", VaultPurpose.title(VaultNoteId("x"))), encrypt("body", VaultPurpose.body(VaultNoteId("x"))), 1, 1, // blank title
        )
        assertIs<AppError.Storage>(assertIs<AppResult.Failure>(repo.getById(VaultNoteId("x"))).error)
    }

    @Test
    fun storeFailurePassesThrough() = runTest {
        store.failWith = AppError.Storage("Storage operation failed")
        assertIs<AppResult.Failure>(repo.getAll())
        assertIs<AppResult.Failure>(repo.upsert(note()))
    }

    @Test
    fun encryptionFailureStoresNothing() = runTest {
        val broken = object : VaultCipher {
            override fun encrypt(plaintext: String, purpose: String): AppResult<String> =
                AppResult.Failure(AppError.NotFound("Vault key is missing"))
            override fun decrypt(encoded: String, purpose: String): AppResult<String> =
                AppResult.Failure(AppError.NotFound("Vault key is missing"))
        }
        assertIs<AppResult.Failure>(VaultNoteRepositoryImpl(store, broken).upsert(note()))
        assertEquals(0, store.rows.size)
    }
}
