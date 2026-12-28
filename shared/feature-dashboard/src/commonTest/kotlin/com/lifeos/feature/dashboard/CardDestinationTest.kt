package com.lifeos.feature.dashboard

import com.lifeos.core.common.result.AppError
import kotlin.test.Test
import kotlin.test.assertEquals

class CardDestinationTest {
    @Test
    fun everyCardTypeLinksToItsMainScreen() {
        assertEquals(DashboardDestination.FINANCE_HOME, FinanceCard(CardState.NoData).destination)
        assertEquals(DashboardDestination.TASKS, TasksTodayCard(CardState.NoData).destination)
        assertEquals(DashboardDestination.HABITS, HabitsCard(CardState.NoData).destination)
        assertEquals(DashboardDestination.DEBTS, DebtCard(CardState.NoData).destination)
    }

    @Test
    fun theLinkDoesNotDependOnTheCardState() { // a failed or empty card must still open its screen
        val failed = DebtCard(CardState.Failed(AppError.Storage("read failed")))
        assertEquals(DashboardDestination.DEBTS, failed.destination)
    }

    @Test
    fun noTwoCardsShareADestination() {
        val destinations = DashboardCardId.entries.map { it.destination() }
        assertEquals(destinations.size, destinations.toSet().size)
    }
}
