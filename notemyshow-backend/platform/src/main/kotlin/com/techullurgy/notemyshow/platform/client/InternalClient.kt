package com.techullurgy.notemyshow.platform.client

import com.techullurgy.notemyshow.common.api.ApiError
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.platform.json.PlatformJson
import com.techullurgy.notemyshow.platform.security.PlatformSecurityProperties
import kotlinx.serialization.SerializationException
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.awaitBodilessEntity

/**
 * Typed, coroutine-friendly client for another service. Errors coming back as [ApiError] bodies are
 * re-thrown as [DomainException]s, so a SAGA step can react to e.g. SEATS_UNAVAILABLE directly.
 */
class InternalClient(builder: WebClient.Builder, baseUrl: String, internalToken: String) {

    @PublishedApi
    internal val webClient: WebClient = builder.clone()
        .baseUrl(baseUrl)
        .defaultHeader(PlatformSecurityProperties.INTERNAL_TOKEN_HEADER, internalToken)
        .build()

    suspend inline fun <reified T : Any> get(path: String, vararg query: Pair<String, Any?>): T = translating {
        webClient.get().uri { b ->
            b.path(path).apply { query.forEach { (k, v) -> if (v != null) queryParam(k, v) } }.build()
        }.retrieve().awaitBody<T>()
    }

    suspend inline fun <reified T : Any> post(path: String, body: Any): T = translating {
        webClient.post().uri(path).bodyValue(body).retrieve().awaitBody<T>()
    }

    suspend fun postWithoutResult(path: String, body: Any) {
        translating { webClient.post().uri(path).bodyValue(body).retrieve().awaitBodilessEntity() }
    }

    @PublishedApi
    internal suspend fun <T> translating(block: suspend () -> T): T = try {
        block()
    } catch (e: WebClientResponseException) {
        val error = try {
            PlatformJson.decodeFromString<ApiError>(e.responseBodyAsString)
        } catch (_: SerializationException) {
            ApiError(ApiError.INTERNAL, "Upstream answered ${e.statusCode}")
        } catch (_: IllegalArgumentException) {
            ApiError(ApiError.INTERNAL, "Upstream answered ${e.statusCode}")
        }
        throw when (error.code) {
            ApiError.NOT_FOUND -> DomainException.NotFound(error.message)
            ApiError.SEATS_UNAVAILABLE -> DomainException.SeatsUnavailable(error.fields.keys.toList())
            else -> DomainException.Upstream(error.code, error.message, error.fields)
        }
    }
}

/** Builds [InternalClient]s that already carry the shared internal token. */
class InternalClientFactory(private val builder: WebClient.Builder, private val properties: PlatformSecurityProperties) {
    fun create(baseUrl: String) = InternalClient(builder, baseUrl, properties.internalToken)
}
