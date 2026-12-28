package com.lifeos.feature.vault

/**
 * P5-2e (PROGRESS D-32). The decision logic of "prove you hold the phone with its screen lock", kept out of androidMain
 * so it runs on the JVM. The Android glue is `keyguardDeviceAuthenticator` (androidMain).
 *
 * - [isDeviceSecure]: the phone has a PIN/pattern/password at all. No lock ⇒ [UnlockDenial.NO_DEVICE_LOCK] and the
 *   system screen is never opened.
 * - [confirm]: opens the system credential screen. `true` = the person passed it, `false` = they backed out,
 *   `null` = the system could not offer the screen (also "no lock").
 *
 * Fails closed: only an explicit `true` is [DeviceAuthResult.Success]. An exception from [confirm] is not caught here;
 * [UnlockVault] turns it into [UnlockDenial.FAILED] (and rethrows cancellation).
 * NOTE (D-25): this is an app-level gate. The Keystore key itself is not tied to the lock screen.
 */
class CredentialDeviceAuthenticator(
    private val isDeviceSecure: () -> Boolean,
    private val confirm: suspend () -> Boolean?,
) : DeviceAuthenticator {
    override suspend fun authenticate(): DeviceAuthResult {
        if (!isDeviceSecure()) return DeviceAuthResult.Denied(UnlockDenial.NO_DEVICE_LOCK)
        return when (confirm()) {
            true -> DeviceAuthResult.Success
            false -> DeviceAuthResult.Denied(UnlockDenial.CANCELLED)
            null -> DeviceAuthResult.Denied(UnlockDenial.NO_DEVICE_LOCK)
        }
    }
}
