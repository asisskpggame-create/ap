package com.lifeos.app

import com.lifeos.app.security.SecurityModel
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.lifeos.core.domain.model.VaultNote
import com.lifeos.core.domain.model.VaultNoteId
import com.lifeos.feature.vault.*
import com.lifeos.feature.vault.ui.*
import java.util.UUID
import kotlinx.coroutines.*

/** A grant is issued only after the password or biometric challenge and is consumed once. */
internal class VaultSession(private val host: MainActivity, val security: SecurityModel) {
    private val holder = lazy {
        val storage = (host.application as LifeApplication).storage
        val auth = object : DeviceAuthenticator {
            override suspend fun authenticate() = if (security.consumeGrant()) DeviceAuthResult.Success
                else DeviceAuthResult.Denied(UnlockDenial.FAILED)
        }
        VaultController(VaultNoteRepositoryImpl(storage.vault, AndroidKeystoreVaultCipher()),
            UnlockVault(auth), VaultLockPolicy(60_000), System::currentTimeMillis)
    }
    val controller by holder
    var denial by mutableStateOf<UnlockDenial?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    private var job: Job? = null

    fun unlock() {
        if (busy || !security.vaultGrant) return
        busy = true
        denial = null
        job = host.lifecycleScope.launch {
            try {
                val result = controller.unlock()
                denial = (result as? UnlockResult.Denied)?.reason
            } finally {
                busy = false
            }
        }
    }

    fun lock() {
        security.consumeGrant()
        if (holder.isInitialized()) controller.lockNow()
    }

    fun close() {
        job?.cancel()
        lock()
    }
}

@Composable
internal fun VaultHome(session: VaultSession, back: () -> Unit) {
    val controller = session.controller
    val state by controller.state.collectAsState()
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf(false) }
    var original by remember { mutableStateOf<VaultNote?>(null) }
    var writing by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    fun dismiss() {
        editing = false
        original = null
        failed = false
    }
    fun run(block: suspend () -> Unit) {
        if (writing || session.busy) return
        writing = true
        failed = false
        scope.launch { try { block() } finally { writing = false } }
    }
    fun exit() {
        session.close()
        back()
    }
    LaunchedEffect(session.security.vaultGrant) {
        if (session.security.vaultGrant) session.unlock()
    }
    VaultAutoLockEffect(controller, state)
    LaunchedEffect(state) { if (state == VaultUiState.Locked) dismiss() }
    BackHandler { if (!writing) { if (editing) dismiss() else exit() } }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        TextButton(onClick = ::exit, enabled = !writing) { Text("بازگشت به خانه") }
        if (editing && state != VaultUiState.Locked) {
            TextButton(onClick = session::lock) { Text("قفل فوری") }
        }
    }
    if (writing || session.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (state == VaultUiState.Locked) {
        Text("محتوای صندوق فقط روی این دستگاه می‌ماند و در پشتیبان عادی قرار نمی‌گیرد.",
            Modifier.padding(vertical = 8.dp), style = MaterialTheme.typography.bodyMedium)
    }
    if (!editing || state == VaultUiState.Locked) {
        if (failed) Text("باز کردن یادداشت ممکن نشد.", color = MaterialTheme.colorScheme.error)
        VaultListScreen(state, session.denial, session.security::refresh, session::lock,
            onAdd = { if (!writing && controller.onActivity()) { dismiss(); editing = true } },
            onOpen = { item -> run {
                val note = withContext(Dispatchers.IO) { controller.open(item.id).getOrNull() }
                if (note != null && controller.checkAutoLock()) {
                    original = note
                    editing = true
                } else failed = true
            } },
            onRetry = { run { withContext(Dispatchers.IO) { controller.refresh() } } },
            onActivity = { controller.onActivity() })
        return
    }
    val note = original
    var title by remember { mutableStateOf(note?.title.orEmpty()) }
    var body by remember { mutableStateOf(note?.body.orEmpty()) }
    var errors by remember { mutableStateOf(emptySet<VaultNoteFormError>()) }
    val id = remember { note?.id ?: VaultNoteId(UUID.randomUUID().toString()) }
    VaultNoteFormScreen(title, body, errors, failed,
        onTitleChange = { if (!writing) title = it }, onBodyChange = { if (!writing) body = it },
        onActivity = { controller.onActivity() },
        onSave = { run {
            val input = VaultNoteFormInput(title, body)
            when (val result = withContext(Dispatchers.IO) { controller.save(input, note, id) }) {
                VaultSaveResult.Saved -> dismiss()
                is VaultSaveResult.Invalid -> errors = result.errors
                is VaultSaveResult.Failed -> failed = true
            }
        } },
        onCancel = { if (!writing) dismiss() },
        onDelete = if (note == null) null else ({ run {
            if (withContext(Dispatchers.IO) { controller.delete(id).isSuccess }) dismiss() else failed = true
        } }),
    )
}
