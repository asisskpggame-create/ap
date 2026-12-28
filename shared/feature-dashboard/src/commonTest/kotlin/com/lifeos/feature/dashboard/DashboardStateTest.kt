package com.lifeos.feature.dashboard

import com.lifeos.core.common.result.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DashboardStateTest {
    @Test
    fun noDataHasNoValue() {
        val state: CardState<Int> = CardState.NoData
        assertNull(state.valueOrNull())
    }

    @Test
    fun failedHasNoValue() {
        val state: CardState<Int> = CardState.Failed(AppError.Storage("read failed"))
        assertNull(state.valueOrNull())
    }

    @Test
    fun aRealZeroIsNotNoData() {
        val zero: CardState<Int> = CardState.Ready(0)
        assertEquals(0, zero.valueOrNull())
        assertNotEquals<CardState<Int>>(CardState.NoData, zero)
    }

    @Test
    fun emptyDashboardHasNoCards() {
        val state = DashboardState(emptyList())
        assertTrue(state.cards.isEmpty())
        assertNull(state.card(DashboardCardId.FINANCE))
    }
}
