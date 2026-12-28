package com.lifeos.core.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.lifeos.core.data.migration.MIGRATION_2_3
import com.lifeos.core.data.migration.MIGRATION_3_4
import com.lifeos.core.data.migration.MIGRATION_4_5
import com.lifeos.core.data.migration.MIGRATION_5_6
import com.lifeos.core.data.migration.MIGRATION_6_7
import com.lifeos.core.domain.planner.*
import java.io.File
import java.nio.file.Files
import kotlin.test.*
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.*

class CalendarStoreTest {
    private val date = LocalDate(2026, 12, 27)
    private val event = CalendarEvent("id", "جلسه", date, 480, 600, "گزارش", Frequency.WEEKLY,
        weekdays = setOf(date.weekIndex()), leads = setOf(10, 60))
    private val now = date.atTehran(470)
    private val state = EventAlarms(event, "revision", now).snooze(date, now)

    @Test fun migrateExistingDatabaseAndReopen() = runTest {
        val dir = Files.createTempDirectory("calendar-test")
        val path = dir.resolve("calendar.db").toString()
        fun open() = Room.databaseBuilder<AppDatabase>(path).setDriver(BundledSQLiteDriver())
            .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7).build()
        try {
            val schema = File("../../docs/schemas/com.lifeos.core.data.AppDatabase/2.json")
            val v2 = Json.parseToJsonElement(schema.readText()).jsonObject.getValue("database").jsonObject
            val connection = BundledSQLiteDriver().open(path)
            try {
                for (item in v2.getValue("entities").jsonArray) {
                    val table = item.jsonObject
                    val name = table.getValue("tableName").jsonPrimitive.content
                    for (part in listOf(item) + table["indices"]?.jsonArray.orEmpty()) {
                        val sql = part.jsonObject.getValue("createSql").jsonPrimitive.content
                        connection.execSQL(sql.replace("\${TABLE_NAME}", name))
                    }
                }
                v2.getValue("setupQueries").jsonArray.forEach { connection.execSQL(it.jsonPrimitive.content) }
                connection.execSQL("INSERT INTO accounts VALUES ('a','بانک','BANK_ACCOUNT',100,NULL,NULL,0)")
                connection.execSQL("PRAGMA user_version=2")
                connection.execSQL("INSERT INTO topics (id,title,startDate,description,priority,isArchived) " +
                    "VALUES ('old','کلاس','2026-12-01','- [x] مرور','HIGH',0)")
                connection.execSQL("INSERT INTO habits (id,title,startDate,category,isArchived) VALUES ('h','ورزش','2026-12-01','HEALTH',0)")
            } finally {
                connection.close()
            }
            val db = open()
            try {
                assertEquals("بانک", db.accountDao().getAll().single().name)
                assertEquals(127, db.habitDao().getAll().single().weekdayMask)
                assertEquals("- [x] مرور", db.topicDao().getAll().single().description)
                assertNull(db.topicDao().getAll().single().blocksJson)
                CalendarStore(db).save(state)
            } finally {
                db.close()
            }
            val reopened = open()
            try {
                val store = CalendarStore(reopened)
                assertEquals(state, store.all().single())
                assertEquals(now + 600000, store.all().single().nextTrigger())
                store.delete(event.id)
                assertTrue(store.all().isEmpty())
            } finally {
                reopened.close()
            }
        } finally {
            dir.toFile().deleteRecursively()
        }
    }

    @Test fun exceptionIsAtomicAndClearsOnlyItsSnooze() = runTest {
        val db = newInMemoryDatabase()
        try {
            val store = CalendarStore(db)
            store.save(state)
            val edited = CalendarEvent("new", "جلسه دوم", date, 620, 680)
            val replacement = EventAlarms(edited, "r", now)
            assertFails { store.detach(event.id, date, replacement.copy(event = edited.copy(id = event.id))) }
            assertEquals(state, store.all().single())
            store.detach(event.id, date, replacement)
            val parent = store.all().single { it.event.id == event.id }
            assertTrue(parent.snoozes.isEmpty())
            assertEquals(listOf(edited), store.all().map { it.event }.onDay(date))
            val next = requireNotNull(parent.event.nextDate(date))
            store.detach(event.id, next, null)
            assertTrue(store.all().map { it.event }.onDay(next).isEmpty())
        } finally {
            db.close()
        }
    }
}
