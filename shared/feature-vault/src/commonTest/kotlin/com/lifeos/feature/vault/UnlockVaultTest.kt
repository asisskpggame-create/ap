package com.lifeos.feature.vault

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private class ScriptedAuthenticator(private val script: () -> DeviceAuthResult) : DeviceAuthenticator {
    var calls = 0
    override suspend fun authenticate(): DeviceAuthResult { calls++; return script() }
}

class UnlockVaultTest {
    @Test
    fun successUnlocksAndStartsTheTimerAfterAuthentication() = runTest {
        var clock = 100L
        val auth = ScriptedAuthenticator { clock = 250L; DeviceAuthResult.Success } // the prompt took 150 ms
        val result = UnlockVault(auth)({ clock })
        assertEquals(UnlockResult.Unlocked(VaultLockState.Unlocked(250)), result)
    }

    @Test
    fun everyDenialKeepsTheVaultLocked() = runTest {
        for (reason in UnlockDenial.entries) {
            val result = UnlockVault(ScriptedAuthenticator { DeviceAuthResult.Denied(reason) })({ 1L })
            assertEquals(UnlockResult.Denied(reason), result)
        }
    }

    @Test
    fun anExceptionFromTheAuthenticatorFailsClosed() = runTest {
        val result = UnlockVault(ScriptedAuthenticator { error("sensor exploded") })({ 1L })
        assertEquals(UnlockResult.Denied(UnlockDenial.FAILED), result)
    }

    @Test
    fun cancellationIsNotSwallowed() = runTest {
        val auth = ScriptedAuthenticator { throw kotlin.coroutines.cancellation.CancellationException("cancelled") }
        assertFailsWith<kotlin.coroutines.cancellation.CancellationException> { UnlockVault(auth)({ 1L }) }
    }
}
