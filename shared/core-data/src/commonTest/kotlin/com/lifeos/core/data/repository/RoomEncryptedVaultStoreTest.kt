package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import com.lifeos.core.data.dao.VaultNoteDao
import com.lifeos.core.data.entity.VaultNoteEntity
import com.lifeos.core.domain.model.VaultNoteId
import com.lifeos.core.domain.repository.EncryptedVaultRecord
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** In-memory vault table: same primary key and the same ordering (newest edit first, then id) as the real DAO. */
class FakeVaultNoteDao(var failWith: Exception? = null) : VaultNoteDao {
    val rows = linkedMapOf<String, VaultNoteEntity>()
    private fun check() { failWith?.let { throw it } }

    override suspend fun insert(note: VaultNoteEntity) {
        check()
        require(note.id !in rows) { "constraint" }
        rows[note.id] = note
    }
    override suspend fun update(note: VaultNoteEntity) { check(); rows[note.id] = note }
    override suspend fun getAll(): List<VaultNoteEntity> {
        check()
        return rows.values.sortedWith(compareByDescending<VaultNoteEntity> { it.updatedAtEpochMillis }.thenBy { it.id })
    }
    override suspend fun getById(id: String): VaultNoteEntity? { check(); return rows[id] }
    override suspend fun delete(id: String) { check(); rows.remove(id) }
}

class RoomEncryptedVaultStoreTest {
    private val dao = FakeVaultNoteDao()
    private val store = RoomEncryptedVaultStore(dao)
    private fun record(id: String, updated: Long = 5) =
        EncryptedVaultRecord(VaultNoteId(id), "vault:v1:t-$id", "vault:v1:b-$id", createdAtEpochMillis = 1, updatedAtEpochMillis = updated)

    @Test
    fun emptyStoreIsSuccess() = runTest {
        assertEquals(emptyList(), store.getAll().getOrNull())
    }

    @Test
    fun upsertInsertsThenReplacesTheSameRow() = runTest {
        assertTrue(store.upsert(record("a", 5)).isSuccess)
        assertEquals(record("a", 5), store.getById(VaultNoteId("a")).getOrNull())
        val edited = record("a", 9).copy(encryptedBody = "vault:v1:new")
        assertTrue(store.upsert(edited).isSuccess)
        assertEquals(1, dao.rows.size)
        assertEquals(edited, store.getById(VaultNoteId("a")).getOrNull())
    }

    @Test
    fun newestEditedComesFirst() = runTest {
        store.upsert(record("old", 1)); store.upsert(record("new", 3)); store.upsert(record("mid", 2))
        assertEquals(listOf("new", "mid", "old"), store.getAll().getOrNull()?.map { it.id.value })
    }

    @Test
    fun missingRowIsNotFoundAndDeletingItSucceeds() = runTest {
        val failure = assertIs<AppResult.Failure>(store.getById(VaultNoteId("nope")))
        assertIs<AppError.NotFound>(failure.error)
        assertTrue(store.delete(VaultNoteId("nope")).isSuccess)
    }

    @Test
    fun deleteRemovesTheRow() = runTest {
        store.upsert(record("a"))
        assertTrue(store.delete(VaultNoteId("a")).isSuccess)
        assertEquals(0, dao.rows.size)
    }

    @Test
    fun damagedRowBecomesStorageFailureNotACrash() = runTest {
        dao.rows["x"] = VaultNoteEntity(" ", "vault:v1:t", "vault:v1:b", 1, 1) // blank id breaks VaultNoteId
        assertIs<AppError.Storage>(assertIs<AppResult.Failure>(store.getAll()).error)
    }

    @Test
    fun storageErrorDoesNotLeakItsMessage() = runTest {
        dao.failWith = IllegalStateException("secret-note-text")
        val error = assertIs<AppError.Storage>(assertIs<AppResult.Failure>(store.getAll()).error)
        assertTrue("secret" !in error.message)
        assertIs<AppResult.Failure>(store.upsert(record("a")))
        assertIs<AppResult.Failure>(store.delete(VaultNoteId("a")))
    }
}
