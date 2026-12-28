package com.lifeos.feature.dashboard

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class CardVisibilityTest {
    private val finance = FinanceCard(CardState.NoData)
    private val tasks = TasksTodayCard(CardState.Ready(TasksTodayData(1, 0, 0)))
    private val state = DashboardState(listOf(finance, tasks))

    private class FakeStore(
        var hidden: Set<DashboardCardId> = emptySet(),
        var failLoad: Boolean = false,
        var failSave: Boolean = false,
    ) : CardVisibilityStore {
        var saveCalls = 0
        override suspend fun loadHidden(): AppResult<Set<DashboardCardId>> =
            if (failLoad) AppResult.Failure(AppError.Storage("load failed")) else AppResult.Success(hidden)

        override suspend fun saveHidden(hidden: Set<DashboardCardId>): AppResult<Unit> {
            saveCalls++
            if (failSave) return AppResult.Failure(AppError.Storage("save failed"))
            this.hidden = hidden
            return AppResult.Success(Unit)
        }
    }

    @Test
    fun hiddenCardIsRemovedAndTheRestIsUntouched() {
        val visible = state.withoutHidden(setOf(DashboardCardId.FINANCE))
        assertEquals(listOf<DashboardCard>(tasks), visible.cards)
    }

    @Test
    fun nothingHiddenKeepsEveryCardAndHidingAllLeavesNone() {
        assertEquals(state, state.withoutHidden(emptySet()))
        assertEquals(emptyList(), state.withoutHidden(DashboardCardId.entries.toSet()).cards)
    }

    @Test
    fun duplicateCardIdsAreRejected() { // guard of DashboardState (left untested in P5-1a)
        assertFailsWith<IllegalArgumentException> { DashboardState(listOf(finance, FinanceCard(CardState.NoData))) }
    }

    @Test
    fun toggleHidesThenShowsAndSaves() = runTest {
        val store = FakeStore()
        val toggle = ToggleCardVisibility(store)
        assertEquals(AppResult.Success(setOf(DashboardCardId.DEBT)), toggle(DashboardCardId.DEBT))
        assertEquals(setOf(DashboardCardId.DEBT), store.hidden)
        assertEquals(AppResult.Success(emptySet<DashboardCardId>()), toggle(DashboardCardId.DEBT))
        assertEquals(emptySet(), store.hidden)
    }

    @Test
    fun failedLoadDoesNotOverwriteTheStoredChoice() = runTest {
        val store = FakeStore(hidden = setOf(DashboardCardId.HABITS), failLoad = true)
        assertIs<AppResult.Failure>(ToggleCardVisibility(store)(DashboardCardId.DEBT))
        assertEquals(0, store.saveCalls)
        assertEquals(setOf(DashboardCardId.HABITS), store.hidden)
    }

    @Test
    fun failedSaveIsReportedAndStoredChoiceStaysTheSame() = runTest {
        val store = FakeStore(hidden = setOf(DashboardCardId.HABITS), failSave = true)
        assertIs<AppResult.Failure>(ToggleCardVisibility(store)(DashboardCardId.DEBT))
        assertEquals(setOf(DashboardCardId.HABITS), store.hidden)
    }
}
