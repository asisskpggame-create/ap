package com.lifeos.app

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.lifeos.core.data.TopicMessage
import com.lifeos.core.domain.model.Topic
import com.lifeos.feature.tasks.searchKey
import java.util.UUID
import kotlinx.coroutines.*

internal fun TopicMessage.summary() = text.ifBlank { if (kind == "photo") "عکس" else "پیام صوتی" }.take(100)

@Composable
internal fun ColumnScope.TopicThread(topic: Topic, model: TasksModel, back: () -> Unit, details: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val list = rememberLazyListState()
    val mic = remember { VoiceCapture(context.applicationContext) }
    var rows by remember { mutableStateOf<List<TopicMessage>>(emptyList()) }
    var pins by remember { mutableStateOf<List<TopicMessage>>(emptyList()) }
    var limit by remember { mutableIntStateOf(40) }
    var revision by remember { mutableIntStateOf(0) }
    var text by rememberSaveable(topic.id.value) { mutableStateOf("") }
    var reply by remember { mutableStateOf<TopicMessage?>(null) }
    var editing by remember { mutableStateOf<TopicMessage?>(null) }
    var removing by remember { mutableStateOf<TopicMessage?>(null) }
    var media by remember { mutableStateOf<String?>(null) }
    var kind by remember { mutableStateOf("text") }
    var recording by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    fun stop() {
        player?.release()
        player = null
        playing = null
    }
    fun discard() {
        mic.cancel()
        recording = false
        stop()
    }
    DisposableEffect(Unit) { onDispose { discard() } }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { discard() }
    LaunchedEffect(revision, limit, search != null) {
        try {
            val data = withContext(Dispatchers.IO) {
                model.extras.thread(topic.id.value, if (search != null) Int.MAX_VALUE else limit) to
                    model.extras.pinned(topic.id.value)
            }
            rows = data.first
            pins = data.second
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = "پیام‌ها خوانده نشدند." }
    }
    fun operation(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = ""
        scope.launch {
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { error = "عملیات انجام نشد. دوباره تلاش کن." }
            finally { busy = false }
        }
    }
    fun play(row: TopicMessage) {
        val same = playing == row.id
        stop()
        if (same) return
        playing = row.id
        operation {
            val encoded = withContext(Dispatchers.IO) { model.extras.attachment(row.id) }
            if (playing == row.id) {
                val audio = MediaPlayer()
                player = audio
                audio.loadVoice(encoded) { ok ->
                    if (audio == player) {
                        stop()
                        if (!ok) error = "پخش صدا ممکن نشد."
                    }
                }
            }
        }
    }
    fun startVoice() {
        stop()
        try {
            mic.start()
            seconds = 0
            recording = true
        } catch (_: Exception) { error = "ضبط صدا در دسترس نیست." }
    }
    fun finishVoice() {
        recording = false
        try {
            media = mic.finish()
            kind = "voice"
        } catch (_: Exception) { error = "ضبط کامل نشد. کمی طولانی‌تر صحبت کن." }
    }
    LaunchedEffect(recording) {
        if (recording) {
            while (seconds < 120) { delay(1000); seconds++ }
            finishVoice()
        }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) startVoice() else error = "برای ویس، مجوز میکروفون لازم است."
    }
    val photo = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) operation {
            media = withContext(Dispatchers.IO) { context.photoMessage(uri) }
            kind = "photo"
        }
    }
    fun send() = operation {
        val old = editing
        val body = text.trim()
        val payload = media
        val message = old?.copy(text = body) ?: TopicMessage(UUID.randomUUID().toString(), topic.id.value,
            System.currentTimeMillis(), kind, body, reply?.id)
        withContext(Dispatchers.IO) {
            if (old == null) model.extras.send(message, payload) else model.extras.edit(message)
        }
        text = ""
        reply = null
        editing = null
        kind = "text"
        media = null
        search = null
        revision++
        list.scrollToItem(0)
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = back) { Text("برگشت") }
        Column(Modifier.weight(1f)) {
            Text(topic.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
            Text("گفت‌وگوی شخصی", style = MaterialTheme.typography.labelSmall)
        }
        TextButton(onClick = { search = if (search == null) "" else null }) { Text(if (search == null) "جست‌وجو" else "بستن") }
        TextButton(onClick = details) { Text("جزئیات") }
    }
    if (search != null) OutlinedTextField(search.orEmpty(), { search = it }, Modifier.fillMaxWidth(),
        singleLine = true, placeholder = { Text("جست‌وجو در پیام‌های این تاپیک") })
    val visible = remember(rows, search) {
        val q = search.orEmpty().searchKey()
        if (q.isEmpty()) rows else rows.filter { q in it.text.searchKey() }
    }
    var jump by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(jump, visible) {
        val id = jump ?: return@LaunchedEffect
        val index = visible.indexOfFirst { it.id == id }
        if (index >= 0) {
            list.animateScrollToItem(index)
            jump = null
        }
    }
    val byId = remember(rows) { rows.associateBy { it.id } }
    if (pins.isNotEmpty()) ChoiceRow {
        pins.forEach { pin ->
            AssistChip(onClick = {
                if (visible.none { it.id == pin.id }) search = ""
                jump = pin.id
            }, label = { Text("سنجاق  •  " + pin.summary().take(28)) })
        }
    }
    if (visible.isEmpty()) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(if (search != null) "پیامی پیدا نشد" else "متن، عکس یا ویس بفرست.\nپیام‌ها روی همین دستگاه ذخیره می‌شوند.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else LazyColumn(Modifier.weight(1f).fillMaxWidth(), reverseLayout = true, state = list,
        verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
        items(visible, key = { it.id }) { row ->
            var menu by remember { mutableStateOf(false) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                Surface(shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(.91f)) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        if (row.reply != null) Text("↪ " + (byId[row.reply]?.summary() ?: "پیام قبلی"),
                            maxLines = 2, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        if (row.kind == "photo") ThreadPhoto(row.id, model)
                        if (row.kind == "voice") TextButton(enabled = !recording && !busy, onClick = { play(row) }) {
                            Text(if (playing == row.id) "■  توقف" else "▶  پخش ویس")
                        }
                        if (row.text.isNotEmpty()) SelectionContainer { Text(row.text) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text((if (row.pinned) "سنجاق  •  " else "") + tehranTime(row.sent),
                                Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
                            Box {
                                TextButton(onClick = { menu = true }, enabled = !busy) { Text("•••") }
                                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                    if (!topic.isArchived) {
                                        DropdownMenuItem(text = { Text("پاسخ") }, onClick = { menu = false; reply = row })
                                        if (text.isBlank() && media == null && !recording) DropdownMenuItem(text = { Text("ویرایش متن") },
                                            onClick = { menu = false; editing = row; text = row.text; reply = null })
                                        DropdownMenuItem(text = { Text(if (row.pinned) "برداشتن سنجاق" else "سنجاق کردن") }, onClick = {
                                            menu = false
                                            operation {
                                                withContext(Dispatchers.IO) { model.extras.edit(row.copy(pinned = !row.pinned)) }
                                                revision++
                                            }
                                        })
                                        if (row.text.isNotBlank()) DropdownMenuItem(text = { Text("تبدیل به کار") },
                                            onClick = { menu = false; model.edit(null, topic = topic, title = row.text.take(180)) })
                                        DropdownMenuItem(text = { Text("حذف پیام") }, onClick = { menu = false; removing = row })
                                    } else DropdownMenuItem(text = { Text("بایگانی شده") }, onClick = { menu = false })
                                }
                            }
                        }
                    }
                }
            }
        }
        if (rows.size >= limit && search == null) item {
            TextButton(onClick = { limit += 40 }) { Text("پیام‌های قدیمی‌تر") }
        }
    }
    removing?.let { row ->
        AlertDialog(onDismissRequest = { removing = null }, text = { Text("این پیام و پیوست آن حذف شود؟") },
            confirmButton = { TextButton(onClick = {
                removing = null
                operation {
                    if (playing == row.id) stop()
                    withContext(Dispatchers.IO) { model.extras.delete(row.id) }
                    if (editing?.id == row.id) { editing = null; text = "" }
                    revision++
                }
            }) { Text("حذف") } }, dismissButton = { TextButton(onClick = { removing = null }) { Text("انصراف") } })
    }
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
    if (topic.isArchived) return
    Column(Modifier.fillMaxWidth().glass(22).padding(8.dp)) {
        if (recording) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("ضبط  " + seconds.fa() + " ثانیه", Modifier.weight(1f))
                TextButton(onClick = ::discard) { Text("لغو") }
                Button(onClick = ::finishVoice) { Text("پایان ضبط") }
            }
        } else {
            if (reply != null || editing != null || media != null) Row(verticalAlignment = Alignment.CenterVertically) {
                Text(when {
                    editing != null -> "ویرایش پیام"
                    media != null -> if (kind == "photo") "عکس آمادهٔ ارسال" else "ویس آمادهٔ ارسال"
                    else -> "پاسخ به " + reply?.summary().orEmpty()
                }, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                TextButton(enabled = !busy, onClick = {
                    if (editing != null) text = ""
                    editing = null; reply = null; kind = "text"; media = null
                }) { Text("لغو") }
            }
            OutlinedTextField(text, { text = it.take(16000) }, Modifier.fillMaxWidth(), enabled = !busy,
                maxLines = 4, placeholder = { Text("پیام بنویس…") })
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (editing == null && media == null) {
                    TextButton(enabled = !busy, onClick = { photo.launch("image/*") }) { Text("＋ عکس") }
                    TextButton(enabled = !busy, onClick = {
                        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
                            startVoice() else permission.launch(Manifest.permission.RECORD_AUDIO)
                    }) { Text("ویس") }
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = { send() }, enabled = !busy && (text.isNotBlank() || media != null || editing?.kind in setOf("photo", "voice"))) {
                    Text(if (editing == null) "ارسال" else "ذخیره")
                }
            }
        }
    }
}

@Composable
private fun ThreadPhoto(id: String, model: TasksModel) {
    var full by remember { mutableStateOf(false) }
    var failed by remember(id) { mutableStateOf(false) }
    val image by produceState<android.graphics.Bitmap?>(null, id, full) {
        value = withContext(Dispatchers.IO) {
            runCatching { decodePhoto(model.extras.attachment(id), full) }.getOrNull()
        }
        failed = value == null
    }
    image?.let { bitmap ->
        Image(bitmap.asImageBitmap(), "عکس پیام", Modifier.fillMaxWidth().heightIn(max = 240.dp).clickable { full = true })
        if (full) Dialog(onDismissRequest = { full = false }) {
            Image(bitmap.asImageBitmap(), "نمای کامل", Modifier.fillMaxWidth().clickable { full = false })
        }
    } ?: Text(if (failed) "عکس قابل نمایش نیست" else "در حال خواندن تصویر…")
}
