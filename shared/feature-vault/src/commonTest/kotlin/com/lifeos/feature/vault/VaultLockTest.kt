package com.lifeos.feature.vault

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VaultLockTest {
    private val policy = VaultLockPolicy(autoLockAfterMillis = 1_000)
    private val unlockedAt100 = VaultLockState.Unlocked(100)

    @Test
    fun lockedIsNeverUnlocked() = assertFalse(VaultLockState.Locked.isUnlocked(0, policy))

    @Test
    fun staysUnlockedInsideTheTimeout() {
        assertTrue(unlockedAt100.isUnlocked(100, policy))
        assertTrue(unlockedAt100.isUnlocked(1_099, policy))
    }

    @Test
    fun locksExactlyAtTheTimeout() {
        assertFalse(unlockedAt100.isUnlocked(1_100, policy))
        assertFalse(unlockedAt100.isUnlocked(5_000, policy))
    }

    @Test
    fun clockGoingBackwardsFailsClosed() = assertFalse(unlockedAt100.isUnlocked(99, policy))

    @Test
    fun checkedTurnsAnExpiredSessionIntoLocked() {
        assertEquals(unlockedAt100, unlockedAt100.checked(500, policy))
        assertEquals(VaultLockState.Locked, unlockedAt100.checked(1_100, policy))
    }

    @Test
    fun activityRestartsTheIdleTimer() {
        val touched = unlockedAt100.afterActivity(900, policy)
        assertEquals(VaultLockState.Unlocked(900), touched)
        assertTrue(touched.isUnlocked(1_899, policy)) // would already be locked without the touch
        assertFalse(touched.isUnlocked(1_900, policy))
    }

    @Test
    fun activityNeverRevivesALockedOrExpiredSession() {
        assertEquals(VaultLockState.Locked, VaultLockState.Locked.afterActivity(10, policy))
        assertEquals(VaultLockState.Locked, unlockedAt100.afterActivity(1_100, policy))
    }

    @Test
    fun nonPositiveTimeoutIsRejected() {
        assertFailsWith<IllegalArgumentException> { VaultLockPolicy(0) }
        assertFailsWith<IllegalArgumentException> { VaultLockPolicy(-5) }
    }
}
