package com.lifeos.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifeos.core.domain.model.*
import com.lifeos.core.domain.topic.topicDashboardStats
import com.lifeos.feature.tasks.*
import java.util.UUID
import kotlinx.datetime.LocalDate

@Composable
internal fun TopicBrowser(
    state: WorkState, today: LocalDate, model: TasksModel,
    query: String, search: (String) -> Unit, filter: Int, setFilter: (Int) -> Unit,
    folderId: String?, navigate: (String?) -> Unit, privateNotes: () -> Unit, open: (String) -> Unit,
) {
    val latest by produceState<Map<String, com.lifeos.core.data.TopicMessage>>(emptyMap(), state.topics) {
        value = runCatching { model.extras.latest() }.getOrDefault(emptyMap())
    }
    val tree = remember(state.topics) { TopicTree(state.topics) }
    val folder = tree.folder(folderId?.let(::TopicId))
    val path = remember(folder, tree) { tree.path(folder?.id) }
    val groups = remember(state.tasks) { state.tasks.orEmpty().groupBy { it.topicId } }
    val list = rememberLazyListState()
    val drag = remember { WorkspaceDrag() }
    var invalid by remember { mutableStateOf(false) }
    var journal by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf<String?>(null) }
    if (name != null) AlertDialog(onDismissRequest = { name = null },
        title = { Text("گفت‌وگوی جدید") },
        text = { OutlinedTextField(name.orEmpty(), { name = it.take(120) }, singleLine = true,
            label = { Text("نام تاپیک") }) },
        confirmButton = { Button(enabled = !name.isNullOrBlank() && !state.busy, onClick = {
            model.saveTopic(Topic(TopicId(UUID.randomUUID().toString()), name.orEmpty().trim(), today,
                parentId = folder?.id), open = true)
            name = null
        }) { Text("ساخت و ورود") } },
        dismissButton = { TextButton(onClick = { name = null }) { Text("انصراف") } })
    var history by remember { mutableStateOf<Topic?>(null) }
    var removing by remember { mutableStateOf<Topic?>(null) }
    if (journal || history != null) JournalDialog(state, model, history) { journal = false; history = null }
    removing?.let { node ->
        TrashTopicDialog(node, { removing = null }) { removing = null; model.trashTopic(node) }
    }
    val global = filter != 0 || query.isNotBlank()
    val matches = remember(state.topics, folder, query, filter, latest) {
        state.topics.filter {
            (global || it.parentId == folder?.id) && it.isArchived == (filter == 2) &&
                (filter != 1 || it.endDate != null) &&
                (it.matches(query) || query.searchKey() in latest[it.id.value]?.summary().orEmpty().searchKey())
        }.sortedWith(compareByDescending<Topic> { it.isFolder }
            .thenByDescending { if (filter == 1) null else latest[it.id.value]?.sent }.thenBy { it.endDate == null }
            .thenBy { it.endDate }.thenByDescending { it.priority.weight }.thenBy { it.title })
    }
    fun enter(id: TopicId?) {
        search("")
        setFilter(0)
        invalid = false
        navigate(id?.value)
    }
    fun create(isFolder: Boolean) {
        enter(folder?.id)
        model.changeTopic(Topic(TopicId(UUID.randomUUID().toString()), "…", today, parentId = folder?.id,
            isFolder = isFolder))
    }
    BackHandler(folder != null || global) { enter(if (global) folder?.id else folder?.parentId) }
    LaunchedEffect(folderId, query, filter) { list.scrollToItem(0) }
    DragHost(drag, Modifier.fillMaxSize(), label = { id -> matches.find { it.id.value == id }?.title.orEmpty() },
        scroll = { _, dy -> if (dy != 0f) list.scrollBy(dy) },
        drop = { id ->
            val target = drag.lane()
            val item = matches.find { it.id.value == id }
            if (item != null && target != null && !state.busy && target != id) {
                val parent = if (target == "up") folder?.parentId else TopicId(target)
                invalid = !tree.canPlace(item.id, parent) || !tree.valid(item.copy(parentId = parent))
                if (!invalid && parent != item.parentId) model.saveTopic(item.copy(parentId = parent))
            }
        }) {
        LazyColumn(Modifier.fillMaxSize(), state = list, verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.goals_topics), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { create(true) }) { Text(stringResource(R.string.new_folder)) }
                    Button(onClick = { name = "" }) { Text("＋ تاپیک") }
                }
                ChoiceRow {
                    listOf(R.string.active_items, R.string.goals, R.string.archive).forEachIndexed { index, label ->
                        FilterChip(index == filter, { setFilter(index) }, { Text(stringResource(label)) })
                    }
                }
                ChoiceRow {
                    TextButton(onClick = privateNotes) { Text("یادداشت‌های خصوصی") }
                    TextButton(onClick = { create(false) }) { Text("یادداشت بلوکی") }
                    TextButton(onClick = { journal = true }) { Text(stringResource(R.string.journal)) }
                }
                OutlinedTextField(query, search, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text(stringResource(R.string.topic_search)) })
                if (!global) {
                    ChoiceRow {
                        TextButton(onClick = { enter(null) }) { Text(stringResource(R.string.root_folder)) }
                        path.forEach { parent ->
                            TextButton(onClick = { enter(parent.id) }) { Text("‹ " + parent.title) }
                        }
                    }
                    if (folder != null) {
                        Surface(onClick = { enter(folder.parentId) }, modifier = drag.column("up").fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium, color = if (drag.lane() == "up")
                                MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant) {
                            Text(stringResource(R.string.up_folder), Modifier.padding(12.dp))
                        }
                    }
                    if (matches.any { it.isFolder } || folder != null) {
                        Text(stringResource(R.string.folder_drag), style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (invalid) Text(stringResource(R.string.invalid_folder), color = MaterialTheme.colorScheme.error)
            }
            if (matches.isEmpty()) item {
                Text(stringResource(when {
                    query.isNotBlank() -> R.string.no_matches
                    filter == 2 -> R.string.empty_archive
                    filter == 1 -> R.string.goal_hint
                    else -> R.string.empty_topics
                }))
            }
            items(matches, key = { it.id.value }) { node ->
                val canDrag = !global && !state.busy
                val target = node.isFolder && !global
                val hover = target && drag.lane() == node.id.value
                val modifier = if (target) drag.column(node.id.value) else Modifier
                Card(onClick = {
                    when {
                        node.isFolder && node.isArchived -> model.changeTopic(node)
                        node.isFolder -> enter(node.id)
                        else -> open(node.id.value)
                    }
                }, modifier = modifier.fillMaxWidth().alpha(if (drag.moving == node.id.value) .4f else 1f).glass(20),
                    colors = CardDefaults.cardColors(containerColor = when {
                        hover -> MaterialTheme.colorScheme.primaryContainer
                        node.isFolder -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .7f)
                        else -> androidx.compose.ui.graphics.Color.Transparent
                    })) {
                    Row(Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (canDrag) drag.Handle(node.id.value)
                        Column(Modifier.weight(1f).padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (global && node.parentId != null) Text(tree.path(node.parentId).joinToString(" / ") { it.title },
                                style = MaterialTheme.typography.labelSmall)
                            if (node.isFolder) {
                                Text(node.title, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.folder_count, tree.count(node.id).fa()),
                                    style = MaterialTheme.typography.labelSmall)
                            } else {
                                val stats = remember(node.id, groups, today) {
                                    topicDashboardStats(node.id, groups[node.id].orEmpty(), today)
                                }
                                val last = latest[node.id.value]
                                if (last != null && node.endDate == null && stats.totalCount == 0) {
                                    Text(node.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(tehranTime(last.sent), style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary)
                                } else TopicSummary(node, stats, today)
                                val preview = last?.summary() ?: node.blocks.firstOrNull { it.text.isNotBlank() }?.text ?: node.description
                                if (preview.isNotBlank()) Text(preview, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (node.isFolder) {
                            var menu by remember { mutableStateOf(false) }
                            Box {
                                TextButton(onClick = { menu = true }) { Text(stringResource(R.string.block_actions)) }
                                DropdownMenu(menu, { menu = false }) {
                                    DropdownMenuItem(text = { Text(stringResource(R.string.edit_item)) },
                                        onClick = { menu = false; model.changeTopic(node) })
                                    DropdownMenuItem(text = { Text(stringResource(R.string.versions)) },
                                        onClick = { menu = false; history = node })
                                    DropdownMenuItem(text = { Text(stringResource(R.string.to_trash)) },
                                        enabled = tree.count(node.id) == 0,
                                        onClick = { menu = false; removing = node })
                                }
                            }
                            if (tree.count(node.id) == 0) {
                                TextButton(onClick = {
                                    val updated = node.copy(isArchived = !node.isArchived)
                                    invalid = !tree.valid(updated)
                                    if (!invalid) model.saveTopic(updated)
                                }) { Text(stringResource(if (node.isArchived) R.string.restore else R.string.archive)) }
                            }
                        }
                    }
                }
            }
        }
    }
}
