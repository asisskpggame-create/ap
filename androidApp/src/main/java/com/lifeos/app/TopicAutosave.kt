package com.lifeos.app

import androidx.compose.runtime.*
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.data.WritingDraft
import com.lifeos.core.data.WorkspaceJournal
import com.lifeos.core.domain.model.*
import com.lifeos.feature.tasks.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal enum class SaveStatus { READY, SAVING, SAVED, DRAFT, FAILED }

internal data class WritingFields(
    val title: String, val tag: String, val deadline: String, val priority: TaskPriority,
    val parent: TopicId?, val blocks: List<TopicBlock>,
)

internal fun TopicSession.fields() = WritingFields(title, tag, deadline, priority, parent, blocks)

/** A single writer per editor. Scheduled saves, backgrounding and closing share the same lock. */
internal class TopicAutosave(
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<WorkState>,
    private val journal: () -> WorkspaceJournal,
) {
    private val lock = Mutex()
    private var observer: Job? = null

    fun watch(session: TopicSession) {
        observer?.cancel()
        observer = scope.launch {
            snapshotFlow { session.fields() }.conflate().collect {
                if (session.fields() != session.persisted) {
                    // Conflation bounds write frequency even when typing never pauses.
                    delay(600)
                    persist(session, false)
                }
            }
        }
    }

    fun flush(close: Boolean = false) {
        val session = state.value.topicDraft ?: return
        if (state.value.busy) return
        if (close) state.update { it.copy(busy = true) }
        scope.launch(start = CoroutineStart.UNDISPATCHED) { persist(session, close) }
    }

    private suspend fun persist(session: TopicSession, close: Boolean) = lock.withLock {
        if (state.value.topicDraft !== session) return@withLock
        val fields = session.fields()
        if (fields != session.persisted || session.status == SaveStatus.FAILED || close && session.status == SaveStatus.DRAFT) {
            session.status = SaveStatus.SAVING
            val now = System.currentTimeMillis()
            val topics = state.value.topics
            try {
                val saved = withContext(Dispatchers.IO + NonCancellable) {
                    val tree = TopicTree(topics)
                    val parsed = parseDueDate(fields.deadline, Dates.DEFAULT_ZONE, now)
                    val end = (parsed as? DueDateParse.Valid)?.date
                    val original = session.original
                    val content = original.copy(title = fields.title.trim().ifEmpty { original.title },
                        parentId = fields.parent, description = "", blocks = fields.blocks,
                        priority = fields.priority, tag = fields.tag.trim().ifBlank { null })
                    if (fields.title.isBlank() || parsed == DueDateParse.Invalid ||
                        end != null && end < original.startDate || !tree.valid(content)) {
                        journal().stage(WritingDraft(content, fields.title, fields.deadline), now)
                        null
                    } else {
                        val next = content.copy(endDate = end)
                        journal().save(next, now, session.batch + "/" + now / 60000, finishDraft = true)
                        next
                    }
                }
                session.persisted = fields
                session.status = if (saved == null) SaveStatus.DRAFT else SaveStatus.SAVED
                if (saved != null) state.update { it.withTopic(saved) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                session.status = SaveStatus.FAILED
                if (close) state.update { it.copy(busy = false) }
                return@withLock
            }
        }
        if (close) {
            observer?.cancel()
            state.update { it.copy(topicDraft = null, busy = false, failed = false) }
        }
    }
}

internal fun WorkState.withTopic(topic: Topic): WorkState {
    val updated = topics.filterNot { it.id == topic.id } + topic
    return copy(topics = updated.sortedBy { it.title })
}

internal fun WorkState.resolveRestored(topic: Topic): Topic {
    val tree = TopicTree(topics)
    val parent = topic.parentId?.takeIf { tree.canPlace(topic.id, it) }
    val candidate = topic.copy(parentId = parent)
    if (tree.valid(candidate)) return candidate
    require(candidate.isFolder)
    val active = candidate.copy(isArchived = false)
    if (tree.valid(active)) return active
    return generateSequence(2) { it + 1 }
        .map { active.copy(title = active.title + " (" + it.fa() + ")") }.first(tree::valid)
}
