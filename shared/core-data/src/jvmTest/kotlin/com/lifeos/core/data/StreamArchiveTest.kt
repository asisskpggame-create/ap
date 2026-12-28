package com.lifeos.core.data

import java.io.ByteArrayOutputStream
import kotlinx.coroutines.test.runTest
import kotlin.test.*
import javax.crypto.AEADBadTagException

class StreamArchiveTest {
    private val password = "a practice backup password".toCharArray()

    private fun databases(block: suspend (AppDatabase, AppDatabase) -> Unit) = runTest {
        val source = newInMemoryDatabase()
        val target = newInMemoryDatabase()
        try {
            // More than the 8 MiB limit of format 1.
            val ids = (10..19).map { "photo$it" }
            source.extrasDao().insertMessages(ids.map { TopicMessage(it, "topic", 1, "photo", "") })
            source.extrasDao().insertMedia(ids.map { TopicMedia(it, "A".repeat(1_100_000)) })
            block(source, target)
        } finally {
            source.close()
            target.close()
        }
    }

    private suspend fun archive(db: AppDatabase) =
        ByteArrayOutputStream().also { db.writeArchive(it, password, false) }.toByteArray()

    @Test fun largeAttachmentsRoundTrip() = databases { source, target ->
        val bytes = archive(source)
        assertTrue(bytes.size > SecureArchive.MAX_BYTES)
        target.readArchive(bytes.inputStream(), password)
        assertEquals(source.snapshot(), target.snapshot())
        assertFailsWith<DestinationNotEmpty> { target.readArchive(bytes.inputStream(), password) }
    }

    @Test fun damagedFilesLeaveTheDatabaseEmpty() = databases { source, target ->
        val bytes = archive(source)
        assertFailsWith<AEADBadTagException> {
            target.readArchive(bytes.inputStream(), "another wrong password".toCharArray())
        }
        val altered = bytes.copyOf().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }
        assertFails { target.readArchive(altered.inputStream(), password) }
        assertFails { target.readArchive(bytes.copyOf(bytes.size - 100).inputStream(), password) }
        assertFails { target.readArchive((bytes + 0.toByte()).inputStream(), password) }
        assertTrue(target.snapshot().empty)
    }

    @Test fun formatOneStillRestores() = databases { source, target ->
        source.extrasDao().clearMedia("topic")
        source.extrasDao().clearMessages("topic")
        source.extrasDao().insertMessages(listOf(TopicMessage("note", "topic", 1, "text", "hello")))
        val rows = source.snapshot()
        target.readArchive(SecureArchive.encrypt(rows, password).inputStream(), password)
        assertEquals(rows, target.snapshot())
    }
}
