package com.techullurgy.notemyshow.fake

import com.techullurgy.notemyshow.common.dto.*
import io.ktor.client.request.request
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Status codes and error bodies as the real gateway and services send them. */
class ApiContractTest {

    @Test
    fun `auth - register, verify, login, single-use refresh`() = fakeServerTest {
        val session = signUp("Asha@Example.com", "+91 98765 43210")
        assertEquals("asha@example.com", session.user.email)
        assertTrue(session.user.emailVerified)
        assertEquals(15 * 60L, session.expiresInSeconds)

        val login = decode<AuthResult>(post("/api/v1/auth/login", encode(LoginRequest("asha@example.com", "password123"))))
        assertNotNull(login.session)

        val bad = post("/api/v1/auth/login", encode(LoginRequest("asha@example.com", "nope")))
        assertEquals(HttpStatusCode.Unauthorized, bad.status)
        assertEquals("UNAUTHORIZED" to "Invalid email or password", bad.error())

        val again = post("/api/v1/auth/register", encode(RegisterRequest("A", "asha@example.com", "+919999999999", "password123")))
        assertEquals(HttpStatusCode.Conflict, again.status)

        val refreshed = post("/api/v1/auth/refresh", encode(RefreshTokenRequest(session.refreshToken)))
        assertEquals(HttpStatusCode.OK, refreshed.status)
        assertNotEquals(session.refreshToken, decode<AuthSession>(refreshed).refreshToken)
        assertEquals(HttpStatusCode.Unauthorized, post("/api/v1/auth/refresh", encode(RefreshTokenRequest(session.refreshToken))).status)

        val me = decode<UserProfileDto>(get("/api/v1/users/me", session.accessToken))
        assertEquals(session.user.id, me.id)
        val patched = call(HttpMethod.Patch, "/api/v1/users/me", encode(UpdateProfileRequest(preferredCityId = "chennai")), session.accessToken)
        assertEquals("chennai", decode<UserProfileDto>(patched).preferredCityId)
    }

    @Test
    fun `phone login with an otp`() = fakeServerTest {
        signUp("asha@example.com", "+919876543210")
        val challenge = decode<OtpChallenge>(post("/api/v1/auth/otp/request", encode(OtpRequest("+919876543210"))))
        assertEquals(OtpChannel.SMS, challenge.channel)
        val wrong = post("/api/v1/auth/otp/verify", encode(VerifyOtpRequest(challenge.challengeId, "000000".take(challenge.codeLength))))
        assertNotEquals(HttpStatusCode.OK, wrong.status)
        val ok = post("/api/v1/auth/otp/verify", encode(VerifyOtpRequest(challenge.challengeId, lastCode("+919876543210"))))
        assertEquals(HttpStatusCode.OK, ok.status, ok.bodyAsText())
        assertTrue(decode<AuthSession>(ok).user.phoneVerified)
    }

    @Test
    fun `catalog is public and seeded`() = fakeServerTest {
        assertTrue(decode<List<CityDto>>(get("/api/v1/cities")).any { it.id == "chennai" })
        val movies = decode<List<MovieSummaryDto>>(get("/api/v1/movies?cityId=chennai"))
        assertTrue(movies.isNotEmpty())
        assertEquals(movies.first().id, decode<MovieDetailsDto>(get("/api/v1/movies/${movies.first().id}")).summary.id)
        val theatres = decode<List<TheatreSummaryDto>>(get("/api/v1/theatres?cityId=chennai&lat=13.08&lng=80.27"))
        assertTrue(theatres.isNotEmpty())
        val details = decode<TheatreDetailsDto>(get("/api/v1/theatres/${theatres.first().id}"))
        assertEquals(details.screens.map { it.name }.sorted(), details.screens.map { it.name })
        assertEquals(HttpStatusCode.OK, get("/api/v1/theatres/screens/${details.screens.first().id}/layout").status)
    }

    @Test
    fun `error bodies match spring`() = fakeServerTest {
        assertEquals("NOT_FOUND", get("/api/v1/movies/does-not-exist").error().first)
        assertEquals(HttpStatusCode.NotFound, get("/api/v1/movies/does-not-exist").status)

        val missing = get("/api/v1/movies")
        assertEquals(HttpStatusCode.BadRequest, missing.status)
        assertEquals("VALIDATION_FAILED" to "400 BAD_REQUEST \"Required query parameter 'cityId' is not present.\"", missing.error())

        val notNumber = get("/api/v1/theatres?cityId=chennai&lat=abc&lng=1")
        assertEquals("VALIDATION_FAILED" to "For input string: \"abc\"", notNumber.error())

        assertEquals(HttpStatusCode.Unauthorized, get("/api/v1/bookings").status)
        assertEquals("UNAUTHORIZED" to "Unauthorized", get("/api/v1/users/me").error())
        // A token on a public path is still checked.
        assertEquals(HttpStatusCode.Unauthorized, get("/api/v1/cities", token = "not-a-jwt").status)

        val session = signUp("asha@example.com", "+919876543210")
        val noSuchRoute = get("/api/v1/bookings/x/y/z", session.accessToken)
        assertEquals(HttpStatusCode.NotFound, noSuchRoute.status)
        assertEquals("NOT_FOUND" to "No static resource api/v1/bookings/x/y/z.", noSuchRoute.error())

        val wrongMethod = call(HttpMethod.Delete, "/api/v1/bookings", token = session.accessToken)
        assertEquals(HttpStatusCode.MethodNotAllowed, wrongMethod.status)
        assertEquals("VALIDATION_FAILED" to "Request method 'DELETE' is not supported.", wrongMethod.error())

        val text = call(HttpMethod.Post, "/api/v1/bookings", "hi", session.accessToken, ContentType.Text.Plain)
        assertEquals(HttpStatusCode.UnsupportedMediaType, text.status)
        assertTrue(text.error().second.startsWith("Content type 'text/plain"))

        val empty = call(HttpMethod.Post, "/api/v1/bookings", "", session.accessToken)
        assertEquals("VALIDATION_FAILED" to "400 BAD_REQUEST \"No request body\"", empty.error())

        val gateway = get("/api/v1/elsewhere")
        assertEquals(HttpStatusCode.NotFound, gateway.status)
        assertTrue(gateway.bodyAsText().contains("\"error\":\"Not Found\""))
        assertEquals(HttpStatusCode.NotFound, get("/internal/v1/users/x").status)
        assertEquals("""{"status":"UP"}""", get("/actuator/health").bodyAsText())
    }

    @Test
    fun `cors preflight is answered`() = fakeServerTest {
        val response = client.request("/api/v1/movies") {
            method = HttpMethod.Options
            headers.append(HttpHeaders.Origin, "http://localhost:3000")
            headers.append(HttpHeaders.AccessControlRequestMethod, "POST")
            headers.append(HttpHeaders.AccessControlRequestHeaders, "authorization,content-type")
        }
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("http://localhost:3000", response.headers[HttpHeaders.AccessControlAllowOrigin])
    }
}
