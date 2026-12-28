package com.lifeos.core.data

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.withWriteTransaction
import com.lifeos.core.domain.planner.CalendarEvent
import com.lifeos.core.domain.planner.EventAlarms
import com.lifeos.core.domain.planner.Frequency
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Entity(tableName = "calendar_events")
@Serializable
data class CalendarRow(@PrimaryKey val id: String, val payload: String)

@Dao
interface CalendarDao {
    @Query("SELECT * FROM calendar_events ORDER BY id")
    suspend fun all(): List<CalendarRow>

    @Query("SELECT * FROM calendar_events WHERE id = :id")
    suspend fun find(id: String): CalendarRow?

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun delete(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(row: CalendarRow)

    @Insert
    suspend fun insert(row: CalendarRow)
}

// The series, its exceptions and the alarm cursor must always describe the same revision.
@Serializable
private data class StoredEvent(
    val title: String, val date: LocalDate, val start: Int, val end: Int, val notes: String,
    val frequency: String, val interval: Int, val weekdays: Set<Int>, val until: LocalDate?,
    val leads: Set<Int>, val snoozeMinutes: Int, val excluded: Set<LocalDate>,
    val revision: String, val through: Long, val snoozes: Map<String, Long>,
)

private fun EventAlarms.row() = with(event) {
    val payload = StoredEvent(title, date, start, end, notes, frequency.name, interval, weekdays,
        until, leads, snoozeMinutes, excluded, revision, through, snoozes.mapKeys { it.key.toString() })
    CalendarRow(id, Json.encodeToString(payload))
}

internal fun CalendarRow.decode() = with(Json.decodeFromString<StoredEvent>(payload)) {
    val event = CalendarEvent(id, title, date, start, end, notes, Frequency.valueOf(frequency),
        interval, weekdays, until, leads, snoozeMinutes, excluded)
    EventAlarms(event, revision, through, snoozes.mapKeys { LocalDate.parse(it.key) })
}

class CalendarStore(private val db: AppDatabase) {
    private val dao = db.calendarDao()

    suspend fun all() = dao.all().map { it.decode() }

    suspend fun save(state: EventAlarms) = dao.put(state.row())

    suspend fun delete(id: String) = dao.delete(id)

    /** A changed occurrence becomes independent. A failed insert must not hide the original. */
    suspend fun detach(id: String, day: LocalDate, replacement: EventAlarms?) {
        db.withWriteTransaction {
            val old = requireNotNull(dao.find(id)).decode()
            require(old.event.frequency != Frequency.ONCE && old.event.occursOn(day))
            val parent = old.event.copy(excluded = old.event.excluded + day)
            save(old.copy(event = parent, snoozes = old.snoozes - day))
            if (replacement != null) {
                require(replacement.event.frequency == Frequency.ONCE)
                dao.insert(replacement.row())
            }
        }
    }
}
