package com.lifeos.core.data

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query

enum class JournalKind { VERSION, DRAFT, TRASH_TOPIC, TRASH_TASK, TRASH_DRAFT }

@Entity(tableName = "workspace_journal", indices = [Index(value = ["kind", "owner", "seq"])])
@kotlinx.serialization.Serializable
data class JournalRow(
    @PrimaryKey(autoGenerate = true) val seq: Long = 0,
    val kind: JournalKind,
    val owner: String,
    val savedAt: Long,
    val label: String,
    val payload: String,
    val batch: String? = null,
)

/** Lists never load document bodies. Sequence numbers keep ordering stable across clock changes. */
data class JournalEntry(
    val seq: Long, val kind: JournalKind, val owner: String, val savedAt: Long, val label: String,
)

@Dao
interface JournalDao {
    @Insert
    suspend fun insert(row: JournalRow): Long

    @Query("SELECT * FROM workspace_journal WHERE seq = :seq")
    suspend fun get(seq: Long): JournalRow?

    @Query("SELECT seq,kind,owner,savedAt,label FROM workspace_journal WHERE kind != 'VERSION' ORDER BY seq DESC")
    suspend fun library(): List<JournalEntry>

    @Query("SELECT seq,kind,owner,savedAt,label FROM workspace_journal " +
        "WHERE kind = 'VERSION' AND owner = :id ORDER BY seq DESC")
    suspend fun history(id: String): List<JournalEntry>

    @Query("SELECT batch FROM workspace_journal WHERE kind = 'VERSION' AND owner = :id ORDER BY seq DESC LIMIT 1")
    suspend fun lastBatch(id: String): String?

    @Query("SELECT * FROM workspace_journal WHERE owner = :id AND kind = :kind ORDER BY seq DESC LIMIT 1")
    suspend fun latest(id: String, kind: JournalKind): JournalRow?

    @Query("DELETE FROM workspace_journal WHERE kind = 'VERSION' AND owner = :id AND seq NOT IN " +
        "(SELECT seq FROM workspace_journal WHERE kind = 'VERSION' AND owner = :id ORDER BY seq DESC LIMIT 50)")
    suspend fun trim(id: String)

    @Query("DELETE FROM workspace_journal WHERE seq = :seq")
    suspend fun remove(seq: Long)

    @Query("DELETE FROM workspace_journal WHERE owner = :id AND kind = :kind")
    suspend fun clear(id: String, kind: JournalKind)

    @Query("DELETE FROM topics WHERE id = :id AND NOT EXISTS (SELECT 1 FROM topics WHERE parentId = :id)")
    suspend fun removeLeaf(id: String): Int

    @Query("UPDATE tasks SET topicId = NULL WHERE topicId = :id")
    suspend fun unlinkTasks(id: String)

    @Query("UPDATE habits SET topicId = NULL WHERE topicId = :id")
    suspend fun unlinkHabits(id: String)
}
