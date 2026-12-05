package com.techullurgy.notemyshow.core.network

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.AuthSession
import com.techullurgy.notemyshow.common.dto.RefreshTokenRequest
import com.techullurgy.notemyshow.core.config.AppConfig
import com.techullurgy.notemyshow.core.storage.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Builds the single app-wide [HttpClient] with JSON, timeouts and bearer auth + refresh. */
class HttpClientFactory(
    private val engine: HttpClientEngine,
    private val json: Json,
    private val config: AppConfig,
    private val sessionStore: SessionStore,
) {
    fun create(): HttpClient = HttpClient(engine) {
        expectSuccess = false
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            requestTimeoutMillis = 20_000
            connectTimeoutMillis = 10_000
        }
        install(Logging) { level = LogLevel.INFO }
        install(Auth) {
            bearer {
                loadTokens {
                    sessionStore.session.value?.let { BearerTokens(it.accessToken, it.refreshToken) }
                }
                refreshTokens {
                    val refreshToken = oldTokens?.refreshToken ?: return@refreshTokens null
                    val response = client.post(ApiRoutes.Auth.REFRESH) {
                        markAsRefreshTokenRequest()
                        contentType(ContentType.Application.Json)
                        setBody(RefreshTokenRequest(refreshToken))
                    }
                    if (!response.status.isSuccess()) {
                        sessionStore.clear()
                        return@refreshTokens null
                    }
                    val session = response.body<AuthSession>()
                    sessionStore.save(session)
                    BearerTokens(session.accessToken, session.refreshToken)
                }
                sendWithoutRequest { request ->
                    !request.url.buildString().contains(ApiRoutes.Auth.ROOT)
                }
            }
        }
        defaultRequest {
            url(config.baseUrl)
            contentType(ContentType.Application.Json)
        }
    }
}
