package com.lifeos.feature.dashboard

import com.lifeos.core.common.result.AppResult

/**
 * Hiding a card only removes it from the screen; the underlying data is untouched (P5-1f).
 * The default is "nothing hidden", so a fresh install shows every card.
 */
fun DashboardState.withoutHidden(hidden: Set<DashboardCardId>): DashboardState =
    DashboardState(cards.filterNot { it.id in hidden })

fun Set<DashboardCardId>.toggled(id: DashboardCardId): Set<DashboardCardId> = if (id in this) this - id else this + id

/**
 * Where the user's choice is remembered. Only the interface exists: the real store (DataStore or a Room table)
 * needs the app wiring that is still BLOCKED (D-15, P3-1g), so nothing persists on a device yet (D-23).
 */
interface CardVisibilityStore {
    suspend fun loadHidden(): AppResult<Set<DashboardCardId>>
    suspend fun saveHidden(hidden: Set<DashboardCardId>): AppResult<Unit>
}

/**
 * Flips one card and saves. If loading fails nothing is saved (a failed read must not overwrite the stored choice
 * with a default); if saving fails the caller gets the failure and keeps the old state.
 */
class ToggleCardVisibility(private val store: CardVisibilityStore) {
    suspend operator fun invoke(id: DashboardCardId): AppResult<Set<DashboardCardId>> {
        val current = when (val loaded = store.loadHidden()) {
            is AppResult.Success -> loaded.value
            is AppResult.Failure -> return loaded
        }
        val next = current.toggled(id)
        return store.saveHidden(next).map { next }
    }
}
