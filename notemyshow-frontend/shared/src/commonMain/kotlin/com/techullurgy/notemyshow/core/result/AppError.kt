package com.techullurgy.notemyshow.core.result

sealed interface AppError {
    data object Network : AppError
    data object Unauthorized : AppError
    data object NotFound : AppError
    data class Validation(val message: String, val fields: Map<String, String>) : AppError
    data class SeatsUnavailable(val seats: List<String>) : AppError
    data class Server(val code: String, val message: String) : AppError
    data class Unknown(val message: String?) : AppError
}

/** Human readable copy for an error; kept in one place so every screen speaks the same language. */
fun AppError.userMessage(): String = when (this) {
    AppError.Network -> "You seem to be offline. Check your connection and try again."
    AppError.Unauthorized -> "Your session expired. Please sign in again."
    AppError.NotFound -> "We couldn't find what you were looking for."
    is AppError.Validation -> fields.values.firstOrNull() ?: message
    is AppError.SeatsUnavailable -> "Seats ${seats.joinToString()} were just taken. Please pick others."
    is AppError.Server -> message
    is AppError.Unknown -> message ?: "Something went wrong. Please try again."
}
