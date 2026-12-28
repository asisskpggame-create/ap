package com.lifeos.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.CalendarDateEngine as Dates
import com.lifeos.core.domain.model.*
import com.lifeos.core.data.WritingDraft
import com.lifeos.feature.tasks.*
import com.lifeos.feature.tasks.ui.label
import java.util.UUID
import kotlinx.coroutines.launch

/** Keep the draft and undo history across rotation without putting a large document into a Bundle. */
internal class TopicSession(val original: Topic, val isNew: Boolean, recovered: WritingDraft? = null) {
    private val initialTitle = if (isNew) "" else original.title
    private val initialDeadline = original.endDate?.let { Dates.fromGregorian(it).persian() }.orEmpty()
    private val initial = original.document()
    private val history = BlockHistory(initial)
    var title by mutableStateOf(recovered?.title ?: initialTitle)
    var tag by mutableStateOf(original.tag.orEmpty())
    var priority by mutableStateOf(original.priority)
    var deadline by mutableStateOf(recovered?.deadline ?: initialDeadline)
    var parent by mutableStateOf(original.parentId)
    var blocks by mutableStateOf(initial)
        private set
    val canUndo get() = history.canUndo
    val canRedo get() = history.canRedo
    val batch = UUID.randomUUID().toString()
    var persisted by mutableStateOf(fields())
    var status by mutableStateOf(if (recovered == null) SaveStatus.READY else SaveStatus.DRAFT)

    fun edit(action: BlockHistory.() -> Unit) {
        history.action()
        blocks = history.items
    }

    fun apply(template: TopicTemplate) {
        edit { insert(template.create { UUID.randomUUID().toString() }) }
        if (title.isBlank()) title = template.title
    }
}

@Composable
internal fun TopicEditor(draft: TopicSession, state: WorkState, model: TasksModel) {
    val topic = draft.original
    val tree = remember(state.topics) { TopicTree(state.topics) }
    val destinations = remember(tree, topic.id) { tree.destinations(topic.id) }
    var chooseFolder by remember { mutableStateOf(false) }
    var templates by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var error by remember { mutableIntStateOf(0) }
    val drag = remember { WorkspaceDrag() }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val blocks = draft.blocks
    val ids = remember(blocks) { blocks.map { it.id } }
    fun close() = model.flushTopic(close = true)
    fun save() {
        val parsed = parseDueDate(draft.deadline, Dates.DEFAULT_ZONE, System.currentTimeMillis())
        val end = (parsed as? DueDateParse.Valid)?.date
        if (parsed == DueDateParse.Invalid || end != null && end < topic.startDate) {
            error = R.string.goal_invalid
            return
        }
        val result = topic.copy(title = draft.title.trim(), description = "", blocks = blocks,
            priority = draft.priority, tag = draft.tag.trim().ifBlank { null }, endDate = end, parentId = draft.parent)
        if (!tree.valid(result)) {
            error = R.string.invalid_folder
            return
        }
        close()
    }
    fun reveal(index: Int) {
        scope.launch {
            withFrameNanos { }
            list.animateScrollToItem(index + 1)
        }
    }
    fun insertion(): Int {
        val before = drag.insertBefore(ids)
        val raw = if (before != null) ids.indexOf(before)
            else (list.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: blocks.size).coerceAtMost(blocks.size)
        return raw - if (ids.indexOf(drag.moving) in 0 until raw) 1 else 0
    }

    BackHandler { close() }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = ::close) { Text(stringResource(R.string.close_calendar)) }
        Spacer(Modifier.weight(1f))
        if (!topic.isFolder) {
            TextButton(onClick = { draft.edit { undo() } }, enabled = draft.canUndo && !state.busy) {
                Text(stringResource(R.string.undo_block))
            }
            TextButton(onClick = { draft.edit { redo() } }, enabled = draft.canRedo && !state.busy) {
                Text(stringResource(R.string.redo_block))
            }
        }
        Button(onClick = ::save, enabled = !state.busy && draft.title.isNotBlank()) { Text(stringResource(R.string.save)) }
    }
    val status = when {
        draft.status == SaveStatus.FAILED -> R.string.autosave_error
        draft.status == SaveStatus.SAVING || draft.fields() != draft.persisted -> R.string.autosave_busy
        draft.status == SaveStatus.SAVED -> R.string.autosave_done
        draft.status == SaveStatus.DRAFT -> R.string.autosave_partial
        else -> R.string.autosave_ready
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(status), Modifier.weight(1f), style = MaterialTheme.typography.labelMedium,
            color = if (draft.status == SaveStatus.FAILED) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        if (draft.status == SaveStatus.FAILED) TextButton(onClick = { model.flushTopic() }) {
            Text(stringResource(R.string.retry))
        }
    }
    if (error != 0) Text(stringResource(error, Dates.fromGregorian(topic.startDate).persian()),
        color = MaterialTheme.colorScheme.error)
    if (!topic.isFolder) {
        ChoiceRow {
            Box {
                FilledTonalButton(onClick = { adding = true }, enabled = !state.busy) { Text(stringResource(R.string.add_block)) }
                BlockMenu(adding, { adding = false }) { kind ->
                    val next = TopicBlock(UUID.randomUUID().toString(), kind, "")
                    draft.edit { insert(listOf(next)) }
                    reveal(blocks.size)
                }
            }
            OutlinedButton(onClick = { templates = true }, enabled = !state.busy) { Text(stringResource(R.string.templates)) }
        }
    }
    DragHost(drag, Modifier.fillMaxSize(), label = { id -> blocks.find { it.id == id }?.text.orEmpty().ifBlank { "⠿" } },
        scroll = { _, dy -> if (dy != 0f) list.scrollBy(dy) },
        drop = { id -> if (!state.busy) draft.edit { move(id, insertion()) } }) {
        LazyColumn(Modifier.fillMaxSize(), state = list, verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 40.dp)) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(draft.title, { draft.title = it; error = 0 }, Modifier.fillMaxWidth(),
                        enabled = !state.busy, singleLine = true,
                        label = { Text(stringResource(if (topic.isFolder) R.string.folder_name else R.string.topic_title)) })
                    Box {
                        TextButton(onClick = { chooseFolder = true }, enabled = !state.busy) {
                            val folder = destinations.find { it.id == draft.parent }?.label ?: stringResource(R.string.root_folder)
                            Text(stringResource(R.string.in_folder, folder))
                        }
                        DropdownMenu(chooseFolder, { chooseFolder = false }) {
                            DropdownMenuItem(text = { Text(stringResource(R.string.root_folder)) },
                                onClick = { draft.parent = null; chooseFolder = false; error = 0 })
                            destinations.forEach { option ->
                                DropdownMenuItem(text = { Text(option.label) },
                                    onClick = { draft.parent = option.id; chooseFolder = false; error = 0 })
                            }
                        }
                    }
                    if (!topic.isFolder) {
                        OutlinedTextField(draft.tag, { draft.tag = it }, Modifier.fillMaxWidth(), enabled = !state.busy, singleLine = true,
                            label = { Text(stringResource(R.string.topic_tag)) })
                        ChoiceRow {
                            TaskPriority.entries.forEach { choice ->
                                FilterChip(choice == draft.priority, { draft.priority = choice },
                                    { Text(stringResource(choice.label())) }, enabled = !state.busy)
                            }
                        }
                        OutlinedTextField(draft.deadline, { draft.deadline = it; error = 0 }, Modifier.fillMaxWidth(),
                            enabled = !state.busy, singleLine = true, isError = error == R.string.goal_invalid,
                            label = { Text(stringResource(R.string.goal_date)) },
                            supportingText = { Text(stringResource(R.string.goal_hint)) })
                        if (blocks.isEmpty()) Text(stringResource(R.string.block_hint))
                    } else if (!draft.isNew && tree.count(topic.id) > 0) {
                        Text(stringResource(R.string.folder_nonempty))
                    }
                }
            }
            itemsIndexed(blocks, key = { _, block -> block.id }) { index, block ->
                val moving = drag.moving
                if (moving != null && drag.insertBefore(ids) == block.id) DropLine()
                BlockField(block, index, draft, drag, !state.busy)
            }
            if (drag.moving != null && drag.insertBefore(ids) == null) item { DropLine() }
        }
    }
    if (templates) AlertDialog(onDismissRequest = { templates = false },
        title = { Text(stringResource(R.string.templates)) },
        text = {
            LazyColumn {
                item { Text(stringResource(R.string.append_template)) }
                items(TopicTemplate.entries.size) { index ->
                    val template = TopicTemplate.entries[index]
                    TextButton(onClick = {
                        draft.apply(template)
                        templates = false
                        reveal(blocks.size)
                    }) { Text(template.title) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { templates = false }) { Text(stringResource(R.string.cancel)) } })
}
