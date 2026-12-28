package com.lifeos.feature.dashboard

import com.lifeos.core.common.result.AppError

enum class DashboardCardId { FINANCE, TASKS_TODAY, HABITS, DEBT }

/**
 * Content of one card (P5-1a). "No data" is its own case and is NEVER shown as zero (ROADMAP §1 rule 4, P5-1):
 * [NoData] = nothing real to show; [Ready] with a zero inside = a real zero; [Failed] = a repository call failed.
 * No Persian text or formatted numbers here (ROADMAP §3 ✅10); [AppError] messages never hold amounts.
 */
sealed interface CardState<out T> {
    data object NoData : CardState<Nothing>
    data class Ready<out T>(val value: T) : CardState<T>
    data class Failed(val error: AppError) : CardState<Nothing>
}

fun <T> CardState<T>.valueOrNull(): T? = (this as? CardState.Ready)?.value

/** One dashboard card. Every card type lives in its own file (P5-1b..e) and has a fixed [id]. */
sealed interface DashboardCard {
    val id: DashboardCardId
}

/** The ordered cards of the dashboard. Hide/show and persistence of the choice come in P5-1f. */
data class DashboardState(val cards: List<DashboardCard>) {
    init { require(cards.map { it.id }.toSet().size == cards.size) { "Duplicate dashboard card ids" } }

    fun card(id: DashboardCardId): DashboardCard? = cards.firstOrNull { it.id == id }
}
