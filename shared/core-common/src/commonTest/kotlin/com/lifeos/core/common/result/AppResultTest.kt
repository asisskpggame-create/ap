package com.lifeos.core.common.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppResultTest {
    private val failure: AppResult<Int> = AppResult.Failure(AppError.NotFound("x"))

    @Test
    fun successMapsAndFolds() {
        val r: AppResult<Int> = AppResult.Success(2)
        assertTrue(r.isSuccess)
        assertEquals(2, r.getOrNull())
        assertEquals(AppResult.Success(4), r.map { it * 2 })
        assertEquals("ok2", r.fold({ "ok$it" }, { "err" }))
    }

    @Test
    fun failureKeepsErrorAndSkipsMap() {
        assertFalse(failure.isSuccess)
        assertNull(failure.getOrNull())
        assertEquals(failure, failure.map { it * 2 })
        assertEquals("err:x", failure.fold({ "ok" }, { "err:${it.message}" }))
    }
}
