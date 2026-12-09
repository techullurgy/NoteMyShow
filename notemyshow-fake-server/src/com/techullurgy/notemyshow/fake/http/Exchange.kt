package com.techullurgy.notemyshow.fake.http

import com.techullurgy.notemyshow.common.api.ApiError
import com.techullurgy.notemyshow.fake.adapters.FakeJson
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.contentType
import io.ktor.server.request.receiveText
import kotlinx.serialization.SerializationException
import kotlinx.serialization.serializer

/** What a handler answers: a JSON body or an empty response. */
sealed interface Reply {
    val status: HttpStatusCode

    data class Json(val body: String, override val status: HttpStatusCode = HttpStatusCode.OK) : Reply
    data class Empty(override val status: HttpStatusCode) : Reply
}

inline fun <reified T> json(value: T, status: HttpStatusCode = HttpStatusCode.OK): Reply =
    Reply.Json(FakeJson.encodeToString(serializer<T>(), value), status)

/** An HTTP-level failure with the body Spring would send (input errors, 404/405/415, security). */
class HttpFailure(val status: HttpStatusCode, val error: ApiError) : RuntimeException(error.message)

/** The signed-in user, from a verified access token. */
data class Principal(val subject: String?, val email: String?, val roles: List<String>) {
    /** platform `Jwt.userId`: a token without a subject is a programming error (500), as in the real services. */
    val userId: String get() = requireNotNull(subject) { "token without subject" }
    val isAdmin: Boolean get() = "ADMIN" in roles
}

/** One request, as a controller method sees it. */
class Exchange(val call: ApplicationCall, val pathParams: Map<String, String>, val principal: Principal?) {

    fun path(name: String): String = pathParams.getValue(name)

    /** The signed-in user; the security rules guarantee one on non-public routes. */
    val jwt: Principal get() = principal ?: throw HttpFailure(HttpStatusCode.Unauthorized, ApiError(ApiError.UNAUTHORIZED, "Unauthorized"))

    /** platform `Jwt.requireAdmin()`. */
    fun requireAdmin() {
        if (!jwt.isAdmin) throw com.techullurgy.notemyshow.platform.error.DomainException.Forbidden("Administrators only")
    }

    /** `@RequestParam name: String` (required). */
    fun query(name: String): String = call.request.queryParameters[name] ?: throw badRequest("Required query parameter '$name' is not present.")

    /** `@RequestParam(required = false) name: Double?`: blank is absent; a non-number fails like Spring's converter. */
    fun optionalDouble(name: String): Double? {
        val raw = call.request.queryParameters[name]?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return try {
            raw.toDouble()
        } catch (e: NumberFormatException) {
            throw HttpFailure(HttpStatusCode.BadRequest, ApiError(ApiError.VALIDATION, e.message ?: "Type mismatch."))
        }
    }

    /** `@RequestBody body: T`, decoded with the platform JSON settings. */
    suspend inline fun <reified T> body(): T {
        val text = jsonBody(T::class.qualifiedName ?: "body")
        return try {
            FakeJson.decodeFromString(serializer<T>(), text)
        } catch (e: SerializationException) {
            throw HttpFailure(HttpStatusCode.BadRequest, ApiError(ApiError.VALIDATION, e.rootMessage()))
        } catch (e: IllegalArgumentException) {
            throw HttpFailure(HttpStatusCode.BadRequest, ApiError(ApiError.VALIDATION, e.rootMessage()))
        }
    }

    /** `@RequestBody payload: String` with `consumes = application/json`. */
    suspend fun rawJsonBody(): String {
        val type = call.request.contentType()
        if (!type.match(ContentType.Application.Json)) {
            throw HttpFailure(HttpStatusCode.UnsupportedMediaType, ApiError(ApiError.VALIDATION, "Content type '${type.describe()}' not supported"))
        }
        return call.receiveText().ifEmpty { throw badRequest("No request body") }
    }

    @PublishedApi
    internal suspend fun jsonBody(bodyType: String): String {
        val type = call.request.contentType()
        if (!type.match(ContentType.Application.Json) && !(type.contentType == "application" && type.contentSubtype.endsWith("+json"))) {
            throw HttpFailure(
                HttpStatusCode.UnsupportedMediaType,
                ApiError(ApiError.VALIDATION, "Content type '${type.describe()}' not supported for bodyType=$bodyType"),
            )
        }
        return call.receiveText().ifEmpty { throw badRequest("No request body") }
    }

    private fun ContentType.describe(): String = if (this == ContentType.Any) "application/octet-stream" else toString()
}

/** Spring's `ServerWebInputException` text: `400 BAD_REQUEST "<reason>"`. */
fun badRequest(reason: String) = HttpFailure(HttpStatusCode.BadRequest, ApiError(ApiError.VALIDATION, "400 BAD_REQUEST \"$reason\""))

/** The platform GlobalErrorHandler reports the innermost cause's message. */
fun Throwable.rootMessage(): String = generateSequence(this) { it.cause }.last().message ?: "Invalid request"
