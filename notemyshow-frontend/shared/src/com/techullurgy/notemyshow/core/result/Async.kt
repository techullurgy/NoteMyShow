package com.techullurgy.notemyshow.core.result

/** Load state for a piece of screen data. */
sealed interface Async<out T> {
    data object Loading : Async<Nothing>
    data class Success<T>(val data: T) : Async<T>
    data class Failure(val error: AppError) : Async<Nothing>
}

fun <T> AppResult<T>.toAsync(): Async<T> = when (this) {
    is AppResult.Success -> Async.Success(value)
    is AppResult.Failure -> Async.Failure(error)
}

val <T> Async<T>.dataOrNull: T? get() = (this as? Async.Success)?.data
