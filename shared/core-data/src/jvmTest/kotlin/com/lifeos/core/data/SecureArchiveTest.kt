package com.lifeos.core.data

import com.lifeos.core.data.entity.VaultNoteEntity
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.planner.CalendarEvent
import com.lifeos.core.domain.planner.EventAlarms
import com.lifeos.core.domain.planner.Frequency
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.*
import javax.crypto.AEADBadTagException

class SecureArchiveTest {
    private val date = LocalDate(2026, 12, 27)
    private val note = Topic(TopicId("topic"), "متن خصوصی", date)
    private val password = "رمز پشتیبان تمرینی ۱۲۳".toCharArray()

    private fun databases(block: suspend (AppDatabase, AppDatabase) -> Unit) = runTest {
        val source = newInMemoryDatabase()
        val target = newInMemoryDatabase()
        try {
            val journal = WorkspaceJournal(source)
            journal.save(note, 1)
            journal.save(note.copy(title = "نسخه دوم"), 2)
            journal.stage(WritingDraft(note, "", "۱۴۰"), 3)
            val event = CalendarEvent("meeting", "جلسه", date, 600, 720, "متن", Frequency.DAILY)
            CalendarStore(source).save(EventAlarms(event, "rev", 10))
            block(source, target)
        } finally {
            source.close()
            target.close()
        }
    }

    @Test fun portableArchiveIncludesCalendarVersionsDraftsAndTrash() = databases { source, target ->
        val journal = WorkspaceJournal(source)
        val trash = note.copy(id = TopicId("trash"))
        journal.save(trash, 4)
        journal.trashTopic(trash.id, 5)
        val rows = source.snapshot()
        val bytes = SecureArchive.encrypt(rows, password)
        assertFalse(bytes.decodeToString().contains(note.title))
        assertFalse(bytes.contentEquals(SecureArchive.encrypt(rows, password)))
        target.importRows(SecureArchive.decrypt(bytes.inputStream(), password))
        assertEquals(rows, target.snapshot())
        assertEquals(2, WorkspaceJournal(target).library().size)
        assertEquals(1, WorkspaceJournal(target).history(note.id).size)
        assertEquals(CalendarStore(source).all(), CalendarStore(target).all())
    }

    @Test fun rejectsWrongPasswordTamperAndTruncation() = databases { source, _ ->
        val bytes = SecureArchive.encrypt(source.snapshot(), password)
        assertFailsWith<AEADBadTagException> {
            SecureArchive.decrypt(bytes.inputStream(), "wrong-password".toCharArray())
        }
        for (index in listOf(5, 21, 35, bytes.lastIndex)) {
            val altered = bytes.copyOf()
            altered[index] = (altered[index].toInt() xor 1).toByte()
            assertFailsWith<AEADBadTagException> { SecureArchive.decrypt(altered.inputStream(), password) }
        }
        assertFailsWith<IllegalArgumentException> { SecureArchive.decrypt(bytes.take(10).toByteArray().inputStream(), password) }
    }

    @Test fun rollbackEvenWhenLastTableFails() = databases { source, target ->
        val rows = source.snapshot()
        val duplicated = rows.copy(workspaceJournal = rows.workspaceJournal + rows.workspaceJournal.first())
        assertFails { target.importRows(duplicated) }
        assertTrue(target.snapshot().empty)
        target.importRows(rows)
        assertEquals(rows, target.snapshot())
    }

    @Test fun refusesToOverwriteJournalOrCalendar() = databases { source, target ->
        WorkspaceJournal(target).stage(WritingDraft(note, "پیش‌نویس", ""), 2)
        val initial = target.snapshot()
        assertFailsWith<DestinationNotEmpty> { target.importRows(source.snapshot()) }
        assertEquals(initial, target.snapshot())
    }

    @Test fun deviceBoundRowsMigrateLocallyButCannotSilentlyDisappearFromExport() = databases { source, target ->
        val rows = source.snapshot().copy(vaultNotes = listOf(VaultNoteEntity("v","t","b",0,1)))
        target.importRows(rows)
        assertEquals(rows, target.snapshot())
        assertFailsWith<DeviceOnlyNotes> { SecureArchive.encrypt(rows, password) }
    }

    @Test fun rejectsOversizedArchiveBeforeKdf() {
        assertFailsWith<ArchiveTooLarge> {
            SecureArchive.decrypt(ByteArray(SecureArchive.MAX_BYTES + 1).inputStream(), password)
        }
    }

    @Test fun delaysGrowAfterFiveFailuresAndPasswordsAreBounded() {
        assertEquals(0L, PasswordKeys.delayMillis(4))
        assertEquals(30_000L, PasswordKeys.delayMillis(5))
        assertEquals(60_000L, PasswordKeys.delayMillis(6))
        assertEquals(900_000L, PasswordKeys.delayMillis(100))
        for (n in listOf(0, 7, 129)) assertFailsWith<IllegalArgumentException> {
            PasswordKeys.derive(CharArray(n) { 'a' }, ByteArray(16))
        }
    }
}
