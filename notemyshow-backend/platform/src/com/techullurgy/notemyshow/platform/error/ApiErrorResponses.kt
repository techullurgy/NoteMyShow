package com.techullurgy.notemyshow.platform.error

import com.techullurgy.notemyshow.common.api.ApiError
import org.springframework.http.HttpStatus

/** The single place where error codes meet HTTP. */
object ApiErrorResponses {

    fun status(code: String): HttpStatus = when (code) {
        ApiError.VALIDATION -> HttpStatus.BAD_REQUEST
        ApiError.NOT_FOUND -> HttpStatus.NOT_FOUND
        ApiError.CONFLICT, ApiError.SEATS_UNAVAILABLE -> HttpStatus.CONFLICT
        ApiError.UNAUTHORIZED -> HttpStatus.UNAUTHORIZED
        ApiError.FORBIDDEN -> HttpStatus.FORBIDDEN
        ApiError.PAYMENT_FAILED -> HttpStatus.PAYMENT_REQUIRED
        else -> HttpStatus.INTERNAL_SERVER_ERROR
    }

    fun from(exception: DomainException) = ApiError(exception.code, exception.message, exception.fields)
}
