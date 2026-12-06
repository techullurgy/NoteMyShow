package com.techullurgy.notemyshow.feature.booking.data

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.core.network.AppJson
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.MockHttp
import com.techullurgy.notemyshow.testutil.bodyText
import com.techullurgy.notemyshow.testutil.error
import com.techullurgy.notemyshow.testutil.ok
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class RemoteBookingRepositoryTest {
    private val bookingJson = AppJson.encodeToString(BookingDto.serializer(), Fixtures.booking())

    @Test
    fun createPostsShowAndSeats() = runTest {
        val http = MockHttp { ok(bookingJson, HttpStatusCode.Created) }
        val result = RemoteBookingRepository(http.client).create("show-1", listOf("A4", "A5"))

        assertEquals(AppResult.Success(Fixtures.booking()), result)
        assertEquals(HttpMethod.Post, http.last.method)
        assertEquals(ApiRoutes.Bookings.ROOT, http.last.url.encodedPath)
        assertEquals("""{"showId":"show-1","seats":["A4","A5"]}""", http.last.bodyText)
    }

    @Test
    fun createSurfacesTakenSeats() = runTest {
        val http = MockHttp { error(HttpStatusCode.Conflict, """{"code":"SEATS_UNAVAILABLE","message":"m","fields":{"A5":"taken"}}""") }
        assertEquals(AppResult.Failure(AppError.SeatsUnavailable(listOf("A5"))), RemoteBookingRepository(http.client).create("s", listOf("A5")))
    }

    @Test
    fun getAndCancelHitTheBookingResource() = runTest {
        val http = MockHttp { ok(bookingJson) }
        val repo = RemoteBookingRepository(http.client)

        repo.get("NMS1")
        assertEquals(HttpMethod.Get, http.last.method)
        assertEquals(ApiRoutes.Bookings.byId("NMS1"), http.last.url.encodedPath)

        repo.cancel("NMS1")
        assertEquals(HttpMethod.Post, http.last.method)
        assertEquals(ApiRoutes.Bookings.cancel("NMS1"), http.last.url.encodedPath)
    }

    @Test
    fun simulatorPostsTheOutcomeAndAcceptsAnEmptyReply() = runTest {
        val http = MockHttp { error(HttpStatusCode.NoContent) }
        val result = RemotePaymentSimulator(http.client).settle("pi_1", succeeded = false)

        assertEquals(AppResult.Success(Unit), result)
        assertEquals(ApiRoutes.Payments.simulate("pi_1"), http.last.url.encodedPath)
        assertEquals("""{"succeeded":false}""", http.last.bodyText)
    }
}
