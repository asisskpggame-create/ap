package com.lifeos.feature.vault.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext

/** How many vault screens currently want the window protected. Main thread only (composition runs there). */
private class Protection(val owned: Boolean, var holders: Int = 0)
private val protections = mutableMapOf<android.view.Window, Protection>()

/**
 * P5-2e (D-35). While this is in the composition, the Activity window has `FLAG_SECURE`: no screenshots, no screen
 * recording, and a blank preview in the recent-apps list. Reference-counted, so moving from the list to the form (one
 * enters before the other leaves) never drops the flag in between. Every vault screen calls it itself.
 *
 * Limits: it protects the Activity window only. A Dialog is its own window, so a dialog in the vault must never show
 * note content (the delete confirmation shows a fixed sentence). Written for a single-Activity app. Not verified on a
 * device (BLOCKED_DEVICE).
 */
@Composable
fun SecureWindowEffect() {
    val window = LocalContext.current.findActivity()?.window
    DisposableEffect(window) {
        if (window != null) {
            val protection = protections.getOrPut(window) {
                Protection(window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE == 0)
            }
            protection.holders++
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (window != null) {
                val protection = protections[window]
                if (protection != null && --protection.holders == 0) {
                    protections.remove(window)
                    if (protection.owned) window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
        }
    }
}

internal fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
