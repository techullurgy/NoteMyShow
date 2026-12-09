package com.techullurgy.notemyshow.fake.adapters

import com.techullurgy.notemyshow.common.api.ApiError
import com.techullurgy.notemyshow.platform.error.DomainException
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import kotlin.coroutines.cancellation.CancellationException

/** Same settings as the platform's `PlatformJson`, the only JSON codec of every real service. */
val FakeJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
}

/**
 * A call from one fake "service" to another. In the real system this is an HTTP call through the
 * platform's `InternalClient`, so the callee's failure reaches the caller as an `ApiError` body and is
 * re-thrown the way `InternalClient.translating` does. Doing the same here keeps every error message
 * identical, quirks included (a downstream NOT_FOUND message is wrapped again by `NotFound`).
 */
internal suspend fun <T> crossService(block: suspend () -> T): T = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: DomainException) {
    throw translate(ApiError(e.code, e.message, e.fields))
} catch (e: Exception) {
    // The callee's GlobalErrorHandler answers 500 with this body for anything unexpected.
    throw translate(ApiError(ApiError.INTERNAL, "Something went wrong"))
}

private fun translate(error: ApiError): DomainException = when (error.code) {
    ApiError.NOT_FOUND -> DomainException.NotFound(error.message)
    ApiError.SEATS_UNAVAILABLE -> DomainException.SeatsUnavailable(error.fields.keys.toList())
    else -> DomainException.Upstream(error.code, error.message, error.fields)
}

/** A value after a trip through the wire (or a JSON column): encoded and decoded with [FakeJson]. */
internal inline fun <reified T> wire(value: T): T = FakeJson.decodeFromString(serializer<T>(), FakeJson.encodeToString(serializer<T>(), value))
