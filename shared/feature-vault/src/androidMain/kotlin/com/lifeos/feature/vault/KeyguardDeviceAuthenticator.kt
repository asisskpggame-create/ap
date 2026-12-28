package com.lifeos.feature.vault

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent

/**
 * Starts [intent] through the host's activity-result machinery and returns its result code. The vault module has no
 * Activity of its own, so `androidApp` implements this (e.g. with an `ActivityResultContracts.StartActivityForResult`
 * launcher and a `CompletableDeferred`). Wiring is NOT written yet (PROGRESS D-15).
 */
fun interface ActivityResultBridge {
    suspend fun startForResult(intent: Intent): Int
}

/**
 * P5-2e. Thin glue (no decisions): the phone's own PIN/pattern/password screen via `KeyguardManager`. It needs no new
 * dependency, so no `androidx.biometric` version had to be guessed (D-32). It does not offer fingerprint/face on its
 * own; the system screen may. Untested on a device (BLOCKED_DEVICE): the decisions live in [CredentialDeviceAuthenticator].
 */
fun keyguardDeviceAuthenticator(context: Context, bridge: ActivityResultBridge): DeviceAuthenticator {
    val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    return CredentialDeviceAuthenticator(
        isDeviceSecure = { keyguard?.isDeviceSecure == true },
        confirm = {
            val intent = keyguard?.createConfirmDeviceCredentialIntent(null, null)
            if (intent == null) null else bridge.startForResult(intent) == Activity.RESULT_OK
        },
    )
}
