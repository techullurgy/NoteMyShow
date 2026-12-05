package com.techullurgy.notemyshow.common.api

import kotlinx.serialization.Serializable

/** Error body returned by every service for non-2xx responses. */
@Serializable
data class ApiError(
    val code: String,
    val message: String,
    val fields: Map<String, String> = emptyMap()
) {
    companion object Codes {
        const val VALIDATION = "VALIDATION_FAILED"
        const val NOT_FOUND = "NOT_FOUND"
        const val CONFLICT = "CONFLICT"
        const val UNAUTHORIZED = "UNAUTHORIZED"
        const val FORBIDDEN = "FORBIDDEN"
        const val SEATS_UNAVAILABLE = "SEATS_UNAVAILABLE"
        const val PAYMENT_FAILED = "PAYMENT_FAILED"
        const val INTERNAL = "INTERNAL_ERROR"
    }
}
