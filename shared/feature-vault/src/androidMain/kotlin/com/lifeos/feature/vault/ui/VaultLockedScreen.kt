package com.lifeos.feature.vault.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lifeos.feature.vault.R
import com.lifeos.feature.vault.UnlockDenial

/**
 * P5-2n. Stateless lock screen. It shows NO note data, no count and no title: only the lock message, the reason the
 * last unlock attempt was refused ([lastDenial], null before the first attempt) and one button.
 * What happens on [onUnlock] (device authentication) is decided by the caller.
 */
@Composable
fun VaultLockedScreen(
    lastDenial: UnlockDenial?,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(stringResource(R.string.vault_locked_title), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.vault_locked_hint), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            if (lastDenial != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(lastDenial.messageRes()),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onUnlock) { Text(stringResource(R.string.vault_unlock)) }
        }
    }
}

/** One fixed Persian sentence per refusal reason; nothing from the authenticator is ever shown. */
internal fun UnlockDenial.messageRes(): Int = when (this) {
    UnlockDenial.CANCELLED -> R.string.vault_denied_cancelled
    UnlockDenial.NO_DEVICE_LOCK -> R.string.vault_denied_no_device_lock
    UnlockDenial.FAILED -> R.string.vault_denied_failed
}
