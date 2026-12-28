package com.lifeos.core.data

import androidx.room3.*
import com.lifeos.core.data.entity.HabitCheckInEntity
import com.lifeos.core.domain.model.Habit
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "topic_messages", indices = [Index(value = ["topicId", "sent"])])
data class TopicMessage(
    @PrimaryKey val id: String,
    val topicId: String,
    val sent: Long,
    val kind: String,
    val text: String,
    val reply: String? = null,
    val pinned: Boolean = false,
) {
    init {
        require(id.isNotBlank() && topicId.isNotBlank() && sent >= 0)
        require(kind in setOf("text", "photo", "voice"))
        require(text.length <= 16000 && (kind != "text" || text.isNotBlank()))
    }
}

@Serializable
@Entity(tableName = "topic_media")
data class TopicMedia(@PrimaryKey val id: String, val encoded: String) {
    init { require(encoded.length in 1..1200000) }
}

@Serializable
@Entity(tableName = "habit_amounts", primaryKeys = ["habitId", "day"])
data class HabitAmount(val habitId: String, val day: String, val amount: Int) {
    init { require(amount in 1..99999); LocalDate.parse(day) }
}

@Dao
interface ExtrasDao {
    @Query("SELECT * FROM topic_messages WHERE topicId = :topic ORDER BY sent DESC, id DESC LIMIT :limit")
    suspend fun thread(topic: String, limit: Int): List<TopicMessage>

    @Query("SELECT * FROM topic_messages WHERE topicId = :topic AND pinned = 1 ORDER BY sent DESC")
    suspend fun pinned(topic: String): List<TopicMessage>

    @Query("""
        SELECT m.* FROM topic_messages AS m
        WHERE m.id = (SELECT r.id FROM topic_messages AS r WHERE r.topicId = m.topicId
                      ORDER BY r.sent DESC, r.id DESC LIMIT 1)
    """)
    suspend fun latest(): List<TopicMessage>

    @Query("SELECT * FROM topic_messages ORDER BY id")
    suspend fun messages(): List<TopicMessage>

    @Query("SELECT COALESCE(SUM(length(encoded)), 0) FROM topic_media")
    suspend fun mediaSize(): Long

    @Query("SELECT * FROM topic_media ORDER BY id")
    suspend fun media(): List<TopicMedia>

    @Query("SELECT id FROM topic_media ORDER BY id")
    suspend fun mediaIds(): List<String>

    @Query("SELECT encoded FROM topic_media WHERE id = :id")
    suspend fun attachment(id: String): String?

    @Query("SELECT * FROM habit_amounts ORDER BY habitId, day")
    suspend fun amounts(): List<HabitAmount>

    @Insert suspend fun insertMessages(rows: List<TopicMessage>)
    @Insert suspend fun insertMedia(rows: List<TopicMedia>)
    @Insert suspend fun insertAmounts(rows: List<HabitAmount>)

    @Update suspend fun update(row: TopicMessage): Int

    @Query("DELETE FROM topic_media WHERE id = :id")
    suspend fun removeMedia(id: String)

    @Query("DELETE FROM topic_messages WHERE id = :id")
    suspend fun removeMessage(id: String)

    @Query("DELETE FROM topic_media WHERE id IN (SELECT id FROM topic_messages WHERE topicId = :topic)")
    suspend fun clearMedia(topic: String)

    @Query("DELETE FROM topic_messages WHERE topicId = :topic")
    suspend fun clearMessages(topic: String)

    @Query("DELETE FROM habit_amounts WHERE habitId = :id AND day = :day")
    suspend fun removeAmount(id: String, day: String)
}

class WorkspaceExtras(private val db: AppDatabase) {
    private val dao = db.extrasDao()
    suspend fun latest() = dao.latest().associateBy { it.topicId }
    suspend fun thread(topic: String, limit: Int) = dao.thread(topic, limit)
    suspend fun pinned(topic: String) = dao.pinned(topic)
    suspend fun attachment(id: String) = requireNotNull(dao.attachment(id))
    suspend fun amounts() = dao.amounts()

    suspend fun send(row: TopicMessage, encoded: String?) {
        require((row.kind == "text") == (encoded == null))
        db.withWriteTransaction {
            check(db.topicDao().getById(row.topicId) != null)
            dao.insertMessages(listOf(row))
            if (encoded != null) dao.insertMedia(listOf(TopicMedia(row.id, encoded)))
        }
    }

    suspend fun edit(row: TopicMessage) { check(dao.update(row) == 1) }

    suspend fun delete(id: String) {
        db.withWriteTransaction {
            dao.removeMedia(id)
            dao.removeMessage(id)
        }
    }

    suspend fun record(habit: Habit, date: LocalDate, amount: Int) {
        require(amount in 0..habit.target)
        val day = date.toString()
        val id = habit.id.value
        db.withWriteTransaction {
            dao.removeAmount(id, day)
            db.habitDao().deleteCheckIn(id, day)
            if (amount == habit.target) db.habitDao().insertCheckIn(HabitCheckInEntity(id, day))
            else if (amount > 0) dao.insertAmounts(listOf(HabitAmount(id, day, amount)))
        }
    }
}
