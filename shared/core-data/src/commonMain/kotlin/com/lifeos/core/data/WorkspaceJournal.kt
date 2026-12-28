package com.lifeos.core.data

import androidx.room3.withWriteTransaction
import com.lifeos.core.data.JournalKind.*
import com.lifeos.core.data.backup.TaskDto
import com.lifeos.core.data.backup.TopicDto
import com.lifeos.core.data.backup.toDomain
import com.lifeos.core.data.backup.toDto
import com.lifeos.core.data.entity.toDomain
import com.lifeos.core.data.entity.toEntity
import com.lifeos.core.data.entity.toSubtaskEntities
import com.lifeos.core.domain.model.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Raw title/deadline can be incomplete while typing. They never bypass Topic validation. */
data class WritingDraft(val content: Topic, val title: String, val deadline: String)

@Serializable
private data class DraftPayload(val topic: TopicDto, val title: String, val deadline: String)

private fun JournalRow.draft(): WritingDraft {
    val data = Json.decodeFromString<DraftPayload>(payload)
    return WritingDraft(data.topic.toDomain(), data.title, data.deadline)
}

private fun JournalRow.topic() = Json.decodeFromString<TopicDto>(payload).toDomain()
private fun JournalRow.task() = Json.decodeFromString<TaskDto>(payload).toDomain()

internal fun JournalRow.validatePayload() {
    require(seq > 0)
    val id = when (kind) {
        TRASH_TOPIC, VERSION -> topic().id.value
        TRASH_TASK -> task().id.value
        DRAFT, TRASH_DRAFT -> draft().content.id.value
    }
    require(id == owner)
}

data class JournalPreview(val topic: Topic? = null, val task: Task? = null, val draft: WritingDraft? = null)

class WorkspaceJournal(private val db: AppDatabase) {
    private val log = db.journalDao()
    private val topics = db.topicDao()
    private val tasks = db.taskDao()

    suspend fun library() = log.library()
    suspend fun history(id: TopicId) = log.history(id.value)
    suspend fun draft(id: TopicId) = log.latest(id.value, DRAFT)?.draft()

    private suspend fun read(entry: JournalEntry): JournalRow {
        val row = requireNotNull(log.get(entry.seq))
        check(row.owner == entry.owner && row.kind == entry.kind)
        return row
    }

    suspend fun preview(entry: JournalEntry): JournalPreview {
        val row = read(entry)
        return when (row.kind) {
            TRASH_TOPIC, VERSION -> JournalPreview(topic = row.topic())
            TRASH_TASK -> JournalPreview(task = row.task())
            DRAFT, TRASH_DRAFT -> JournalPreview(draft = row.draft())
        }
    }

    suspend fun stage(draft: WritingDraft, now: Long) {
        val content = draft.content
        val payload = Json.encodeToString(DraftPayload(content.toDto(), draft.title, draft.deadline))
        db.withWriteTransaction {
            check(log.latest(content.id.value, TRASH_TOPIC) == null)
            log.clear(content.id.value, DRAFT)
            log.insert(JournalRow(kind = DRAFT, owner = content.id.value, savedAt = now,
                label = draft.title.ifBlank { content.blocks.firstOrNull()?.text.orEmpty().take(60) }, payload = payload))
        }
    }

    /** Each editing interval checkpoints its starting state. Restoring is always a fresh checkpoint. */
    suspend fun save(topic: Topic, now: Long, batch: String? = null, finishDraft: Boolean = false) {
        db.withWriteTransaction {
            check(log.latest(topic.id.value, TRASH_TOPIC) == null)
            writeTopic(topic, now, batch)
            if (finishDraft) log.clear(topic.id.value, DRAFT)
        }
    }

    private suspend fun writeTopic(topic: Topic, now: Long, batch: String?) {
        val id = topic.id.value
        val old = topics.getById(id)?.toDomain()
        if (old == topic) return
        if (old == null) {
            topics.insert(topic.toEntity())
            return
        }
        if (batch == null || log.lastBatch(id) != batch) {
            log.insert(JournalRow(kind = VERSION, owner = id, savedAt = now, label = old.title,
                payload = Json.encodeToString(old.toDto()), batch = batch))
            log.trim(id)
        }
        topics.update(topic.toEntity())
    }

    suspend fun trashTopic(id: TopicId, now: Long) {
        db.withWriteTransaction {
            val topic = requireNotNull(topics.getById(id.value)).toDomain()
            check(log.removeLeaf(id.value) == 1)
            log.latest(id.value, DRAFT)?.let { moveDraft(it, now) }
            log.insert(JournalRow(kind = TRASH_TOPIC, owner = id.value, savedAt = now,
                label = topic.title, payload = Json.encodeToString(topic.toDto())))
        }
    }

    suspend fun trashTask(id: TaskId, now: Long) {
        db.withWriteTransaction {
            val task = requireNotNull(tasks.getById(id.value)).toDomain(tasks.getSubtasksOf(id.value))
            log.insert(JournalRow(kind = TRASH_TASK, owner = id.value, savedAt = now,
                label = task.title, payload = Json.encodeToString(task.toDto())))
            tasks.deleteSubtasksOf(id.value)
            tasks.delete(id.value)
        }
    }

    private suspend fun moveDraft(row: JournalRow, now: Long) {
        log.insert(row.copy(seq = 0, kind = TRASH_DRAFT, savedAt = now))
        log.remove(row.seq)
    }

    suspend fun trashDraft(entry: JournalEntry, now: Long) {
        require(entry.kind == DRAFT)
        db.withWriteTransaction { moveDraft(read(entry), now) }
    }

    suspend fun restoreTopic(entry: JournalEntry, now: Long, resolve: (Topic) -> Topic) {
        require(entry.kind == VERSION || entry.kind == TRASH_TOPIC)
        db.withWriteTransaction {
            val saved = read(entry).topic()
            val restored = resolve(saved)
            check(restored.id == saved.id)
            val exists = topics.getById(entry.owner) != null
            check(exists == (entry.kind == VERSION))
            // A pending invalid edit must not mask the restored version when the editor reopens.
            log.latest(entry.owner, DRAFT)?.let { moveDraft(it, now) }
            writeTopic(restored, now, null)
            if (entry.kind == TRASH_TOPIC) log.remove(entry.seq)
        }
    }

    suspend fun restoreTask(entry: JournalEntry) {
        require(entry.kind == TRASH_TASK)
        db.withWriteTransaction {
            val task = read(entry).task()
            val link = task.topicId?.takeIf { topics.getById(it.value) != null || log.latest(it.value, TRASH_TOPIC) != null }
            tasks.insert(task.copy(topicId = link).toEntity())
            if (task.subtasks.isNotEmpty()) tasks.insertSubtasks(task.toSubtaskEntities())
            log.remove(entry.seq)
        }
    }

    /** Restore a discarded draft as a new draft so it cannot replace a later edit. */
    suspend fun restoreDraft(entry: JournalEntry, newId: TopicId, now: Long) {
        require(entry.kind == TRASH_DRAFT)
        db.withWriteTransaction {
            val draft = read(entry).draft()
            check(topics.getById(newId.value) == null && log.latest(newId.value, DRAFT) == null)
            stage(draft.copy(content = draft.content.copy(id = newId)), now)
            log.remove(entry.seq)
        }
    }

    suspend fun purge(entry: JournalEntry) {
        require(entry.kind in setOf(TRASH_TOPIC, TRASH_TASK, TRASH_DRAFT))
        db.withWriteTransaction {
            read(entry)
            if (entry.kind == TRASH_TOPIC) {
                db.extrasDao().clearMedia(entry.owner)
                db.extrasDao().clearMessages(entry.owner)
                log.unlinkTasks(entry.owner)
                log.unlinkHabits(entry.owner)
                log.clear(entry.owner, VERSION)
            }
            log.remove(entry.seq)
        }
    }
}
