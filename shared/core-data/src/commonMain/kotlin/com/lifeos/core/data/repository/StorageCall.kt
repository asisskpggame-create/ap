package com.lifeos.core.data.repository

import com.lifeos.core.common.result.AppError
import com.lifeos.core.common.result.AppResult
import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs a storage action and turns any exception into [AppResult.Failure] (callers never see raw exceptions, P1-5).
 * The message is a fixed generic text: exception messages can contain row values (amounts, card digits), which must
 * never reach logs or UI (ROADMAP §6). Cancellation is rethrown, not swallowed.
 */
internal suspend inline fun <T> storageCall(block: () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppResult.Failure(AppError.Storage("Storage operation failed"))
    }
