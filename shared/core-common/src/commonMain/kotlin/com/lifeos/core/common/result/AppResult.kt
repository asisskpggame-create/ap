package com.lifeos.core.common.result

/** Typed failure reasons. Messages must never contain amounts, card numbers or SMS text (ROADMAP §6). */
sealed interface AppError {
    val message: String

    data class Validation(override val message: String) : AppError
    data class NotFound(override val message: String) : AppError
    data class Storage(override val message: String) : AppError
}

/** Success-or-failure value returned by repositories (ROADMAP P1-5); callers never see raw exceptions. */
sealed interface AppResult<out T> {
    data class Success<out T>(val value: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>

    val isSuccess: Boolean get() = this is Success

    fun getOrNull(): T? = (this as? Success)?.value

    fun <R> map(transform: (T) -> R): AppResult<R> = when (this) {
        is Success -> Success(transform(value))
        is Failure -> this
    }

    fun <R> fold(onSuccess: (T) -> R, onFailure: (AppError) -> R): R = when (this) {
        is Success -> onSuccess(value)
        is Failure -> onFailure(error)
    }
}
