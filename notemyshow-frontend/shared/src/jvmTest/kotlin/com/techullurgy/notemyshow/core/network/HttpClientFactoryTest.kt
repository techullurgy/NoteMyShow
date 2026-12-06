package com.techullurgy.notemyshow.core.network

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.AuthSession
import com.techullurgy.notemyshow.testutil.FakeSessionStore
import com.techullurgy.notemyshow.testutil.MockHttp
import com.techullurgy.notemyshow.testutil.TestData
import com.techullurgy.notemyshow.testutil.bodyText
import com.techullurgy.notemyshow.testutil.error
import com.techullurgy.notemyshow.testutil.ok
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import com.techullurgy.notemyshow.common.dto.CreateBookingRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HttpClientFactoryTest {
    private val refreshed = AuthSession("access-2", "refresh-2", 900, TestData.user)

    @Test
    fun requestsGoToTheBaseUrlAsJson() = runTest {
        val http = MockHttp()
        http.client.post("/api/v1/bookings") { setBody(CreateBookingRequest("s1", listOf("A1"))) }

        assertEquals("https://api.test/api/v1/bookings", http.last.url.toString())
        assertEquals("application/json", http.last.body.contentType?.withoutParameters().toString())
        assertEquals("""{"showId":"s1","seats":["A1"]}""", http.last.bodyText)
    }

    @Test
    fun signedInRequestsCarryTheAccessToken() = runTest {
        val http = MockHttp(FakeSessionStore(TestData.session))
        http.client.get(ApiRoutes.Bookings.ROOT)

        assertEquals("Bearer access-1", http.last.headers[HttpHeaders.Authorization])
    }

    @Test
    fun signedOutRequestsCarryNoToken() = runTest {
        val http = MockHttp(FakeSessionStore())
        http.client.get(ApiRoutes.Movies.ROOT)

        assertNull(http.last.headers[HttpHeaders.Authorization])
    }

    @Test
    fun authEndpointsNeverSendTheTokenUpFront() = runTest {
        val http = MockHttp(FakeSessionStore(TestData.session))
        http.client.post(ApiRoutes.Auth.LOGIN)

        assertNull(http.last.headers[HttpHeaders.Authorization])
    }

    @Test
    fun expiredTokenIsRefreshedSavedAndTheRequestRetried() = runTest {
        val store = FakeSessionStore(TestData.session)
        val http = MockHttp(store) { request ->
            when {
                request.url.encodedPath == ApiRoutes.Auth.REFRESH -> ok(AppJson.encodeToString(AuthSession.serializer(), refreshed))
                request.headers[HttpHeaders.Authorization] == "Bearer access-1" -> error(HttpStatusCode.Unauthorized)
                else -> ok("[]")
            }
        }

        val response = http.client.get(ApiRoutes.Bookings.ROOT)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(refreshed, store.session.value)
        val refresh = http.requests.single { it.url.encodedPath == ApiRoutes.Auth.REFRESH }
        assertTrue(refresh.bodyText.contains("refresh-1"))
        assertEquals("Bearer access-2", http.last.headers[HttpHeaders.Authorization])
    }

    @Test
    fun failedRefreshSignsTheUserOut() = runTest {
        val store = FakeSessionStore(TestData.session)
        val http = MockHttp(store) { request ->
            if (request.url.encodedPath == ApiRoutes.Auth.REFRESH) error(HttpStatusCode.Unauthorized)
            else error(HttpStatusCode.Unauthorized)
        }

        val response = http.client.get(ApiRoutes.Bookings.ROOT)

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertNull(store.session.value)
        assertEquals(1, store.clears)
    }
}
