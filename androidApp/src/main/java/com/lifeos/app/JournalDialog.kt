package com.lifeos.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.data.JournalEntry
import com.lifeos.core.data.JournalKind.*
import com.lifeos.core.data.JournalPreview
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.BlockKind
import com.lifeos.core.domain.planner.clockLabel
import com.lifeos.feature.tasks.noteLines
import com.lifeos.feature.tasks.searchKey
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CancellationException

internal fun tehranTime(epoch: Long): String {
    val local = Instant.ofEpochMilli(epoch).atZone(ZoneId.of("Asia/Tehran"))
    return Dates.fromGregorian(Dates.today(epoch)).persian() + "  •  " + clockLabel(local.hour * 60 + local.minute)
}

@Composable
internal fun JournalDialog(state: WorkState, model: TasksModel, topic: Topic? = null, close: () -> Unit) {
    var draftTab by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selected by remember(state.journalRevision) { mutableStateOf<JournalEntry?>(null) }
    var confirmDelete by remember(state.journalRevision) { mutableStateOf<Boolean?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    var failure by remember { mutableStateOf(false) }
    var rows by remember { mutableStateOf<List<JournalEntry>?>(null) }
    var preview by remember { mutableStateOf<JournalPreview?>(null) }
    val item = selected
    LaunchedEffect(topic?.id, state.journalRevision, retry, item) {
        failure = false
        try {
            if (item == null) {
                preview = null
                rows = model.entries(topic?.id)
            } else preview = model.preview(item)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) { failure = true }
    }
    fun back() {
        if (!state.busy) {
            if (item == null) close() else { selected = null; preview = null }
        }
    }
    Dialog(onDismissRequest = ::back, properties = DialogProperties(usePlatformDefaultWidth = false,
        securePolicy = SecureFlagPolicy.SecureOn)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().imePadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(if (topic != null) R.string.versions else if (draftTab) R.string.drafts else R.string.trash),
                        Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = ::back, enabled = !state.busy) { Text(stringResource(R.string.back)) }
                }
                if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (failure || state.failed) {
                    Text(stringResource(R.string.db_error), color = MaterialTheme.colorScheme.error)
                    if (failure) TextButton(onClick = { retry++ }) { Text(stringResource(R.string.retry)) }
                }
                if (item == null) {
                    if (topic == null) ChoiceRow {
                        FilterChip(!draftTab, { draftTab = false; query = "" }, { Text(stringResource(R.string.trash)) })
                        FilterChip(draftTab, { draftTab = true; query = "" }, { Text(stringResource(R.string.drafts)) })
                    }
                    Text(stringResource(if (topic != null) R.string.versions_hint else if (draftTab)
                        R.string.draft_hint else R.string.trash_hint), style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text(stringResource(R.string.journal_search)) })
                    val matches = rows?.filter { (it.kind == DRAFT) == draftTab && query.searchKey() in it.label.searchKey() }
                    if (matches == null && !failure) CircularProgressIndicator()
                    if (matches?.isEmpty() == true) Text(stringResource(R.string.journal_empty))
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(matches.orEmpty(), key = { it.seq }) { entry ->
                            Card(onClick = { selected = entry }, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(entry.label.ifBlank { stringResource(R.string.untitled) }, maxLines = 2,
                                        overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                                    val kind = when (entry.kind) {
                                        TRASH_TASK -> R.string.tasks
                                        TRASH_DRAFT, DRAFT -> R.string.drafts
                                        TRASH_TOPIC -> R.string.topics
                                        VERSION -> R.string.before_edit
                                    }
                                    Text(stringResource(kind) + "  •  " + tehranTime(entry.savedAt),
                                        style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                } else {
                    val data = preview
                    if (data == null) {
                        if (!failure) CircularProgressIndicator()
                    } else {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(tehranTime(item.savedAt))
                            val note = data.topic ?: data.draft?.content
                            Text((data.draft?.title ?: note?.title ?: data.task?.title).orEmpty()
                                .ifBlank { stringResource(R.string.untitled) }, style = MaterialTheme.typography.titleLarge)
                            if (note != null) {
                                val due = data.draft?.deadline ?: note.endDate?.let { Dates.fromGregorian(it).persian() }
                                if (!due.isNullOrBlank()) Text(due)
                                note.tag?.let { Text(it) }
                                note.noteLines().forEach { block ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (block.kind == BlockKind.CHECK || block.kind == BlockKind.DONE)
                                            Checkbox(block.kind == BlockKind.DONE, null)
                                        NoteContent(block, Modifier.weight(1f))
                                    }
                                }
                            }
                            data.task?.let { task ->
                                Text(task.description)
                                task.subtasks.forEach { Text((if (it.isCompleted) "✓ " else "○ ") + it.title) }
                            }
                        }
                        ChoiceRow {
                            Button(enabled = !state.busy, onClick = {
                                val draft = data.draft
                                if (item.kind == DRAFT && draft != null) {
                                    close()
                                    model.changeTopic(draft.content)
                                } else confirmDelete = false
                            }) { Text(stringResource(if (item.kind == DRAFT) R.string.resume_draft else R.string.restore)) }
                            if (item.kind != VERSION) TextButton(enabled = !state.busy, onClick = { confirmDelete = true }) {
                                Text(stringResource(if (item.kind == DRAFT) R.string.to_trash else R.string.purge),
                                    color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
    val deleting = confirmDelete
    if (deleting != null && item != null) {
        val message = when {
            deleting && item.kind == DRAFT -> R.string.move_trash_confirm
            deleting -> R.string.purge_confirm
            item.kind == VERSION -> R.string.version_confirm
            item.kind == TRASH_DRAFT -> R.string.restore_draft_confirm
            else -> R.string.restore_confirm
        }
        AlertDialog(onDismissRequest = { confirmDelete = null }, text = { Text(stringResource(message)) },
            confirmButton = { TextButton(onClick = {
                confirmDelete = null
                model.journalAction(item, deleting)
            }) { Text(stringResource(if (!deleting) R.string.restore else if (item.kind == DRAFT) R.string.to_trash else R.string.purge)) } },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text(stringResource(R.string.cancel)) } })
    }
}

@Composable
internal fun TrashTopicDialog(topic: Topic, dismiss: () -> Unit, confirm: () -> Unit) {
    AlertDialog(onDismissRequest = dismiss, title = { Text(topic.title) },
        text = { Text(stringResource(R.string.move_trash_confirm)) },
        confirmButton = { TextButton(onClick = confirm) { Text(stringResource(R.string.to_trash)) } },
        dismissButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.cancel)) } })
}
