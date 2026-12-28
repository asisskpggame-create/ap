package com.lifeos.feature.vault.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import com.lifeos.feature.vault.VaultController
import com.lifeos.feature.vault.VaultUiState
import kotlinx.coroutines.delay

/**
 * P5-2e (D-35): the idle timer. Sleeps exactly until the session would expire, then asks the controller to check; if
 * the person was active meanwhile the session is still live and it sleeps again for the new remainder. It restarts
 * whenever [state] changes (unlock, lock, refresh) and ends by itself once the vault is locked.
 *
 * NOT a guarantee on its own: `delay` does not count time the phone spent asleep, so the app must ALSO call
 * `controller.checkAutoLock()` whenever it returns to the foreground (PROGRESS D-36).
 */
@Composable
fun VaultAutoLockEffect(controller: VaultController, state: VaultUiState) {
    LaunchedEffect(state) {
        while (true) {
            val remaining = controller.millisUntilLock()
            if (remaining == null) {
                controller.checkAutoLock() // locks (and clears the state of) a session that expired but was not yet noticed
                break
            }
            delay(remaining)
            controller.checkAutoLock()
        }
    }
}

/**
 * Reports every pointer event (touch, scroll, drag) to [onActivity] without consuming it, so touching the screen keeps
 * the session alive. Typing is NOT a pointer event: text fields must call [onActivity] from `onValueChange`
 * (the note form does).
 */
fun Modifier.reportVaultActivity(onActivity: () -> Unit): Modifier = pointerInput(onActivity) {
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent(PointerEventPass.Initial)
            onActivity()
        }
    }
}
