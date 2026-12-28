package com.lifeos.feature.vault

/** Whether the vault may show plaintext right now (P5-2i). Pure data; the clock is always passed in. */
sealed interface VaultLockState {
    data object Locked : VaultLockState
    data class Unlocked(val lastActiveAtEpochMillis: Long) : VaultLockState
}

/**
 * Idle time after which the vault locks itself. There is deliberately NO default: how long is a product decision
 * (PROGRESS D-31), so the caller must pass it.
 */
data class VaultLockPolicy(val autoLockAfterMillis: Long) {
    init { require(autoLockAfterMillis > 0) { "Auto-lock timeout must be positive" } }
}

/**
 * Fail closed. Unlocked only while `0 <= now - lastActive < timeout`: exactly at the timeout it is already locked,
 * and a clock that went backwards (now < lastActive) also counts as locked, never as "still fresh".
 */
fun VaultLockState.isUnlocked(nowEpochMillis: Long, policy: VaultLockPolicy): Boolean = when (this) {
    VaultLockState.Locked -> false
    is VaultLockState.Unlocked -> {
        val idle = nowEpochMillis - lastActiveAtEpochMillis
        idle >= 0L && idle < policy.autoLockAfterMillis
    }
}

/** An expired session becomes [VaultLockState.Locked]; a live one is returned unchanged. */
fun VaultLockState.checked(nowEpochMillis: Long, policy: VaultLockPolicy): VaultLockState =
    if (isUnlocked(nowEpochMillis, policy)) this else VaultLockState.Locked

/** User activity restarts the idle timer of a LIVE session. It never unlocks a locked or expired one. */
fun VaultLockState.afterActivity(nowEpochMillis: Long, policy: VaultLockPolicy): VaultLockState =
    if (isUnlocked(nowEpochMillis, policy)) VaultLockState.Unlocked(nowEpochMillis) else VaultLockState.Locked
