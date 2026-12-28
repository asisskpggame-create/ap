package com.lifeos.core.data

import com.lifeos.core.data.entity.VaultNoteEntity
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VaultNoteDaoTest {
    private fun row(id: String, updated: Long) =
        VaultNoteEntity(id, "vault:v1:title-$id", "vault:v1:body-$id", createdAtEpochMillis = 1, updatedAtEpochMillis = updated)

    @Test
    fun insertReadUpdateDelete() = runTest {
        val db = newInMemoryDatabase()
        try {
            val dao = db.vaultNoteDao()
            dao.insert(row("a", 5))
            assertEquals(row("a", 5), dao.getById("a"))

            dao.update(row("a", 9).copy(encryptedBody = "vault:v1:new"))
            assertEquals("vault:v1:new", dao.getById("a")?.encryptedBody)

            dao.delete("a")
            assertNull(dao.getById("a"))
        } finally {
            db.close()
        }
    }

    @Test
    fun newestEditedComesFirst() = runTest {
        val db = newInMemoryDatabase()
        try {
            val dao = db.vaultNoteDao()
            dao.insert(row("old", 1))
            dao.insert(row("new", 3))
            dao.insert(row("mid", 2))
            assertEquals(listOf("new", "mid", "old"), dao.getAll().map { it.id })
        } finally {
            db.close()
        }
    }
}
