package com.techullurgy.notemyshow.platform.error

import com.techullurgy.notemyshow.common.api.ApiError

/**
 * Framework-free failures raised by domain code. The web layer maps each [code] to an HTTP status,
 * so use cases never import Spring.
 */
sealed class DomainException(
    val code: String,
    override val message: String,
    val fields: Map<String, String> = emptyMap(),
) : RuntimeException(message) {

    class NotFound(what: String) : DomainException(ApiError.NOT_FOUND, "$what was not found")

    class Conflict(message: String) : DomainException(ApiError.CONFLICT, message)

    class Validation(message: String, fields: Map<String, String> = emptyMap()) :
        DomainException(ApiError.VALIDATION, message, fields)

    class Unauthorized(message: String = "Authentication required") : DomainException(ApiError.UNAUTHORIZED, message)

    class Forbidden(message: String = "You cannot access this resource") : DomainException(ApiError.FORBIDDEN, message)

    /** [seats] travel as the keys of [fields], which is how clients read them back. */
    class SeatsUnavailable(val seats: List<String>) : DomainException(
        ApiError.SEATS_UNAVAILABLE,
        "Seats ${seats.joinToString()} are no longer available",
        seats.associateWith { "unavailable" },
    )

    class PaymentFailed(message: String) : DomainException(ApiError.PAYMENT_FAILED, message)

    /** A downstream service answered with an error we cannot translate into anything more specific. */
    class Upstream(code: String, message: String, fields: Map<String, String> = emptyMap()) :
        DomainException(code, message, fields)
}

/** Guard helper for domain validation. */
fun ensure(condition: Boolean, field: String, message: () -> String) {
    if (!condition) throw DomainException.Validation(message(), mapOf(field to message()))
}
