package com.techullurgy.notemyshow.fake

import com.techullurgy.notemyshow.common.dto.AuthResult
import com.techullurgy.notemyshow.common.dto.AuthSession
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.common.dto.VerifyOtpRequest
import com.techullurgy.notemyshow.fake.adapters.FakeJson
import com.techullurgy.notemyshow.fake.adapters.SentMessage
import com.techullurgy.notemyshow.fake.http.fakeServer
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.serializer
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.assertEquals

const val ADMIN_EMAIL = "admin@notemyshow.dev"

/** A seeded fake behind Ktor's test engine, plus helpers that speak the public API. */
class FakeServerHarness(val client: HttpClient, val backend: FakeBackend, val messages: List<SentMessage>) {

    suspend fun call(
        method: HttpMethod, path: String, body: String? = null, token: String? = null, type: ContentType? = ContentType.Application.Json,
    ): HttpResponse = client.request(path) {
        this.method = method
        token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
        if (body != null) {
            type?.let { contentType(it) }
            setBody(body)
        }
    }

    suspend fun get(path: String, token: String? = null) = call(HttpMethod.Get, path, token = token)
    suspend fun post(path: String, body: String? = "{}", token: String? = null) = call(HttpMethod.Post, path, body, token)

    /** The last OTP code the fake "sent" to [destination]. */
    fun lastCode(destination: String): String =
        Regex("(\\d{4,8}) is your").find(messages.last { it.destination.equals(destination, ignoreCase = true) }.toString())!!.groupValues[1]

    /** Register, then verify the e-mail with the code the fake sent: a signed-in session. */
    suspend fun signUp(email: String, phone: String, password: String = "password123"): AuthSession {
        val registered = post("/api/v1/auth/register", encode(RegisterRequest("Asha", email, phone, password)))
        assertEquals(HttpStatusCode.OK, registered.status, registered.bodyAsText())
        val challenge = decode<AuthResult>(registered).pendingVerification!!
        val verified = post("/api/v1/auth/email/verify", encode(VerifyOtpRequest(challenge.challengeId, lastCode(email))))
        assertEquals(HttpStatusCode.OK, verified.status, verified.bodyAsText())
        return decode(verified)
    }
}

inline fun <reified T> encode(value: T): String = FakeJson.encodeToString(serializer<T>(), value)

suspend inline fun <reified T> decode(response: HttpResponse): T = FakeJson.decodeFromString(serializer<T>(), response.bodyAsText())

/** The `{code, message}` of an error body. */
suspend fun HttpResponse.error(): Pair<String, String> =
    FakeJson.decodeFromString<JsonObject>(bodyAsText()).let { it["code"]!!.jsonPrimitive.content to it["message"]!!.jsonPrimitive.content }

fun fakeServerTest(config: FakeConfig = FakeConfig(adminEmails = setOf(ADMIN_EMAIL)), block: suspend FakeServerHarness.() -> Unit) {
    val messages = CopyOnWriteArrayList<SentMessage>()
    val backend = FakeBackend(config) { messages += it }
    runBlocking { backend.seed() }
    testApplication {
        application { fakeServer(backend) }
        FakeServerHarness(client, backend, messages).block()
    }
}
