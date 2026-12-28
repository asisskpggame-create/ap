package com.lifeos.feature.dashboard

/**
 * The main screen each card links to (P5-1g). Only names: no navigation graph exists yet (D-15/P3-1g),
 * so mapping a destination to a real route is the app's job later.
 */
enum class DashboardDestination { FINANCE_HOME, TASKS, HABITS, DEBTS }

fun DashboardCardId.destination(): DashboardDestination = when (this) {
    DashboardCardId.FINANCE -> DashboardDestination.FINANCE_HOME
    DashboardCardId.TASKS_TODAY -> DashboardDestination.TASKS
    DashboardCardId.HABITS -> DashboardDestination.HABITS
    DashboardCardId.DEBT -> DashboardDestination.DEBTS
}

val DashboardCard.destination: DashboardDestination get() = id.destination()
