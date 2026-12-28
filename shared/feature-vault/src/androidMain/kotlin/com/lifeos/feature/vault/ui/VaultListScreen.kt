package com.lifeos.feature.vault.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.calendar.CalendarDateEngine
import com.lifeos.feature.vault.R
import com.lifeos.feature.vault.UnlockDenial
import com.lifeos.feature.vault.VaultListItem
import com.lifeos.feature.vault.VaultUiState

/**
 * P5-2o. Stateless: the caller owns [state] (from `VaultController.state`) and every callback.
 * - [VaultUiState.Locked] shows ONLY [VaultLockedScreen]; no list code runs for it.
 * - The list shows each note's title and last-edit date, never the body.
 * - [VaultUiState.Failed] shows one fixed Persian message; the `AppError` text is never displayed.
 * - [onActivity] is called on every pointer event (default: nothing); pass `{ controller.onActivity() }`.
 */
@Composable
fun VaultListScreen(
    state: VaultUiState,
    lastDenial: UnlockDenial?,
    onUnlock: () -> Unit,
    onLock: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (VaultListItem) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onActivity: () -> Unit = {},
) {
    SecureWindowEffect() // every vault screen hides itself from screenshots and the recent-apps preview (D-35)
    val screenModifier = modifier.reportVaultActivity(onActivity) // touches keep the session alive
    when (state) {
        VaultUiState.Locked -> VaultLockedScreen(lastDenial, onUnlock, screenModifier)
        VaultUiState.Empty -> VaultPage(screenModifier, onLock, onAdd) {
            Text(stringResource(R.string.vault_empty), style = MaterialTheme.typography.bodyMedium)
        }
        is VaultUiState.Failed -> VaultPage(screenModifier, onLock, onAdd = null) {
            Text(stringResource(R.string.vault_failed), color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onRetry) { Text(stringResource(R.string.vault_retry)) }
        }
        is VaultUiState.Ready -> VaultPage(screenModifier, onLock, onAdd) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.items, key = { it.id.value }) { VaultNoteRow(it, onOpen) }
            }
        }
    }
}

/** Top row with the lock button (always) and the add button ([onAdd] null hides it), then the page content. */
@Composable
private fun VaultPage(modifier: Modifier, onLock: () -> Unit, onAdd: (() -> Unit)?, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                if (onAdd != null) TextButton(onClick = onAdd) { Text(stringResource(R.string.vault_add)) }
                TextButton(onClick = onLock) { Text(stringResource(R.string.vault_lock_now)) }
            }
            content()
        }
    }
}

@Composable
private fun VaultNoteRow(item: VaultListItem, onOpen: (VaultListItem) -> Unit) {
    val date = CalendarDateEngine.todayJalali(CalendarDateEngine.DEFAULT_ZONE, item.updatedAtEpochMillis).persian()
    Card(modifier = Modifier.fillMaxWidth(), onClick = { onOpen(item) }) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.title, style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.vault_updated, date), style = MaterialTheme.typography.bodySmall)
        }
    }
}
