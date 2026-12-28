package com.lifeos.feature.vault

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CredentialDeviceAuthenticatorTest {
    private var confirmCalls = 0
    private fun authenticator(secure: Boolean, confirm: suspend () -> Boolean?) =
        CredentialDeviceAuthenticator({ secure }) { confirmCalls++; confirm() }

    @Test
    fun noScreenLockIsDeniedAndTheSystemScreenIsNeverOpened() = runTest {
        val result = authenticator(secure = false) { true }.authenticate()
        assertEquals(DeviceAuthResult.Denied(UnlockDenial.NO_DEVICE_LOCK), result)
        assertEquals(0, confirmCalls)
    }

    @Test
    fun onlyAnExplicitConfirmationSucceeds() = runTest {
        assertEquals(DeviceAuthResult.Success, authenticator(secure = true) { true }.authenticate())
    }

    @Test
    fun backingOutIsCancelled() = runTest {
        assertEquals(DeviceAuthResult.Denied(UnlockDenial.CANCELLED), authenticator(secure = true) { false }.authenticate())
    }

    @Test
    fun aSystemThatCannotOfferTheScreenCountsAsNoLock() = runTest {
        assertEquals(DeviceAuthResult.Denied(UnlockDenial.NO_DEVICE_LOCK), authenticator(secure = true) { null }.authenticate())
    }

    @Test
    fun anExceptionEndsAsFailedThroughUnlockVault() = runTest {
        val result = UnlockVault(authenticator(secure = true) { error("activity gone") })({ 5L })
        assertEquals(UnlockResult.Denied(UnlockDenial.FAILED), result)
    }

    @Test
    fun confirmationUnlocksThroughUnlockVault() = runTest {
        val result = UnlockVault(authenticator(secure = true) { true })({ 5L })
        assertEquals(UnlockResult.Unlocked(VaultLockState.Unlocked(5)), result)
    }
}
