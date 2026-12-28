package com.lifeos.feature.vault.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lifeos.feature.vault.R
import com.lifeos.feature.vault.VaultNoteFormError

/**
 * P5-2e. Stateless note form (new or edit). The caller owns the draft ([title], [body]) and the callbacks:
 * - [onActivity] is called on every keystroke so typing keeps the vault session alive (typing is not a touch event).
 * - [errors] / [saveFailed] come from `VaultController.save`; only fixed Persian sentences are shown, never an
 *   `AppError` text.
 * - [onDelete] is null for a new note; for an existing one the delete button asks for confirmation first.
 * - The CALLER must throw the draft away when the vault state becomes `Locked` (the plaintext lives in the draft).
 *   Wiring is not written yet (PROGRESS D-15/D-35).
 */
@Composable
fun VaultNoteFormScreen(
    title: String,
    body: String,
    errors: Set<VaultNoteFormError>,
    saveFailed: Boolean,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onActivity: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    SecureWindowEffect()
    var confirmingDelete by remember { mutableStateOf(false) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(if (onDelete == null) R.string.vault_form_new else R.string.vault_form_edit),
                style = MaterialTheme.typography.titleLarge,
            )
            val titleMissing = VaultNoteFormError.TITLE_REQUIRED in errors
            OutlinedTextField(
                value = title,
                onValueChange = { onActivity(); onTitleChange(it) },
                label = { Text(stringResource(R.string.vault_form_title)) },
                isError = titleMissing,
                supportingText = if (titleMissing) { { Text(stringResource(R.string.vault_form_title_required), color = MaterialTheme.colorScheme.error) } } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = body,
                onValueChange = { onActivity(); onBodyChange(it) },
                label = { Text(stringResource(R.string.vault_form_body)) },
                minLines = 6,
                modifier = Modifier.fillMaxWidth(),
            )
            if (saveFailed) {
                Text(stringResource(R.string.vault_form_save_failed), color = MaterialTheme.colorScheme.error)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSave) { Text(stringResource(R.string.vault_form_save)) }
                TextButton(onClick = onCancel) { Text(stringResource(R.string.vault_form_cancel)) }
                if (onDelete != null) {
                    TextButton(onClick = { confirmingDelete = true }) {
                        Text(stringResource(R.string.vault_form_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
    if (confirmingDelete && onDelete != null) {
        // A Dialog is a separate window (no FLAG_SECURE): fixed text only, never the note's title or body.
        AlertDialog(
            onDismissRequest = { confirmingDelete = false },
            title = { Text(stringResource(R.string.vault_delete_title)) },
            text = { Text(stringResource(R.string.vault_delete_message)) },
            confirmButton = { TextButton(onClick = { confirmingDelete = false; onDelete() }) { Text(stringResource(R.string.vault_form_delete)) } },
            dismissButton = { TextButton(onClick = { confirmingDelete = false }) { Text(stringResource(R.string.vault_form_cancel)) } },
        )
    }
}
