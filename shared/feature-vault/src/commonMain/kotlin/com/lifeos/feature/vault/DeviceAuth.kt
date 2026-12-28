package com.lifeos.feature.vault

import kotlin.coroutines.cancellation.CancellationException

enum class UnlockDenial { CANCELLED, NO_DEVICE_LOCK, FAILED }

sealed interface DeviceAuthResult {
    data object Success : DeviceAuthResult
    data class Denied(val reason: UnlockDenial) : DeviceAuthResult
}

/**
 * Asks the person to prove they hold the phone (device PIN/pattern/password/biometric). Port only (P5-2j): the
 * Android implementation (BiometricPrompt or KeyguardManager) is NOT written yet (PROGRESS D-32).
 * [DeviceAuthResult.Denied] with [UnlockDenial.NO_DEVICE_LOCK] means the phone has no screen lock at all.
 */
interface DeviceAuthenticator {
    suspend fun authenticate(): DeviceAuthResult
}

sealed interface UnlockResult {
    data class Unlocked(val state: VaultLockState.Unlocked) : UnlockResult
    data class Denied(val reason: UnlockDenial) : UnlockResult
}

/**
 * Unlock use case. Fails closed: anything but an explicit [DeviceAuthResult.Success] (cancel, no device lock,
 * failure, or an exception from the authenticator) leaves the vault locked. [now] is read AFTER authentication, so
 * the idle timer starts when the person actually got in, not when the prompt opened.
 */
class UnlockVault(private val authenticator: DeviceAuthenticator) {
    suspend operator fun invoke(now: () -> Long): UnlockResult {
        val auth = try {
            authenticator.authenticate()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return UnlockResult.Denied(UnlockDenial.FAILED)
        }
        return when (auth) {
            DeviceAuthResult.Success -> UnlockResult.Unlocked(VaultLockState.Unlocked(now()))
            is DeviceAuthResult.Denied -> UnlockResult.Denied(auth.reason)
        }
    }
}
