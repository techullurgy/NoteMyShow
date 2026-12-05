package com.techullurgy.notemyshow.platform.error

import com.techullurgy.notemyshow.common.api.ApiError
import kotlinx.serialization.SerializationException
import org.slf4j.LoggerFactory
import org.springframework.core.codec.DecodingException
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.server.ServerWebInputException

/** Turns every failure into the shared [ApiError] body so clients have one error format to parse. */
@RestControllerAdvice
class GlobalErrorHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(DomainException::class)
    fun domain(e: DomainException): ResponseEntity<ApiError> =
        ResponseEntity.status(ApiErrorResponses.status(e.code)).body(ApiErrorResponses.from(e))

    @ExceptionHandler(ServerWebInputException::class, DecodingException::class, SerializationException::class)
    fun badInput(e: Exception): ResponseEntity<ApiError> =
        ResponseEntity.badRequest().body(ApiError(ApiError.VALIDATION, e.rootMessage()))

    @ExceptionHandler(ResponseStatusException::class)
    fun status(e: ResponseStatusException): ResponseEntity<ApiError> {
        val code = when (e.statusCode.value()) {
            404 -> ApiError.NOT_FOUND
            401 -> ApiError.UNAUTHORIZED
            403 -> ApiError.FORBIDDEN
            in 400..499 -> ApiError.VALIDATION
            else -> ApiError.INTERNAL
        }
        return ResponseEntity.status(e.statusCode).body(ApiError(code, e.reason ?: e.statusCode.toString()))
    }

    @ExceptionHandler(Exception::class)
    fun unexpected(e: Exception): ResponseEntity<ApiError> {
        log.error("Unhandled error", e)
        return ResponseEntity.internalServerError().body(ApiError(ApiError.INTERNAL, "Something went wrong"))
    }

    private fun Throwable.rootMessage(): String = generateSequence(this) { it.cause }.last().message ?: "Invalid request"
}
