package com.techullurgy.notemyshow.testutil

import com.techullurgy.notemyshow.core.config.AppConfig
import com.techullurgy.notemyshow.core.network.AppJson
import com.techullurgy.notemyshow.core.network.HttpClientFactory
import com.techullurgy.notemyshow.core.storage.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf

/** Records every request and answers with [handler]; builds the app's real client around it. */
class MockHttp(
    sessionStore: SessionStore = FakeSessionStore(),
    private val handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData = { ok("{}") },
) {
    val requests = mutableListOf<HttpRequestData>()
    val engine = MockEngine { request ->
        requests += request
        handler(request)
    }
    val client: HttpClient = HttpClientFactory(engine, AppJson, AppConfig(BASE_URL, useDemoData = false), sessionStore).create()

    val last: HttpRequestData get() = requests.last()

    companion object {
        const val BASE_URL = "https://api.test"
    }
}

private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

fun MockRequestHandleScope.ok(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
    respond(body, status, jsonHeaders)

fun MockRequestHandleScope.error(status: HttpStatusCode, body: String = "") =
    respond(body, status, if (body.isEmpty()) headersOf() else jsonHeaders)

/** The JSON a request carried, for asserting request bodies. */
val HttpRequestData.bodyText: String
    get() = when (val content = body) {
        is OutgoingContent.ByteArrayContent -> content.bytes().decodeToString()
        else -> ""
    }
