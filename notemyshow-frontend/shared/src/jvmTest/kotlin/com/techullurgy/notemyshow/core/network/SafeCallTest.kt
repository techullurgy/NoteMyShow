package com.techullurgy.notemyshow.core.network

import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.testutil.MockHttp
import com.techullurgy.notemyshow.testutil.error
import com.techullurgy.notemyshow.testutil.ok
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SafeCallTest {
    private suspend fun cities(http: MockHttp): AppResult<List<CityDto>> = safeCall { http.client.get("/cities") }

    @Test
    fun successBodyIsDecoded() = runTest {
        val http = MockHttp { ok("""[{"id":"kochi","name":"Kochi","state":"Kerala","latitude":1.0,"longitude":2.0,"extra":true}]""") }
        assertEquals(AppResult.Success(listOf(CityDto("kochi", "Kochi", "Kerala", 1.0, 2.0))), cities(http))
    }

    @Test
    fun unitEndpointsAcceptAnEmptyNoContentReply() = runTest {
        val http = MockHttp { error(HttpStatusCode.NoContent) }
        assertEquals(AppResult.Success(Unit), safeCall<Unit> { http.client.get("/x") })
    }

    @Test
    fun malformedSuccessBodyIsUnknownError() = runTest {
        val http = MockHttp { ok("""{"oops":1}""") }
        val error = (cities(http) as AppResult.Failure).error
        assertEquals(AppError.Unknown::class, error::class)
    }

    @Test
    fun transportFailureIsNetworkError() = runTest {
        val http = MockHttp { throw java.io.IOException("connection reset") }
        assertEquals(AppResult.Failure(AppError.Network), cities(http))
    }

    @Test
    fun cancellationIsNeverSwallowed() = runTest {
        val http = MockHttp { throw CancellationException("left the screen") }
        assertFailsWith<CancellationException> { cities(http) }
    }

    @Test
    fun unauthorizedAndNotFoundWinOverAnyBody() = runTest {
        val body = """{"code":"X","message":"m"}"""
        assertEquals(AppResult.Failure(AppError.Unauthorized), cities(MockHttp { error(HttpStatusCode.Unauthorized, body) }))
        assertEquals(AppResult.Failure(AppError.NotFound), cities(MockHttp { error(HttpStatusCode.NotFound, body) }))
    }

    @Test
    fun seatsUnavailableListsTheTakenSeats() = runTest {
        val http = MockHttp { error(HttpStatusCode.Conflict, """{"code":"SEATS_UNAVAILABLE","message":"taken","fields":{"A1":"taken","A2":"taken"}}""") }
        assertEquals(AppResult.Failure(AppError.SeatsUnavailable(listOf("A1", "A2"))), cities(http))
    }

    @Test
    fun validationKeepsFieldMessages() = runTest {
        val http = MockHttp { error(HttpStatusCode.BadRequest, """{"code":"VALIDATION_FAILED","message":"fix","fields":{"email":"bad"}}""") }
        assertEquals(AppResult.Failure(AppError.Validation("fix", mapOf("email" to "bad"))), cities(http))
    }

    @Test
    fun otherApiErrorsBecomeServerErrors() = runTest {
        val http = MockHttp { error(HttpStatusCode.PaymentRequired, """{"code":"PAYMENT_FAILED","message":"declined"}""") }
        assertEquals(AppResult.Failure(AppError.Server("PAYMENT_FAILED", "declined")), cities(http))
    }

    @Test
    fun errorWithoutApiBodyReportsTheStatus() = runTest {
        val http = MockHttp { error(HttpStatusCode.BadGateway, "<html>bad gateway</html>") }
        assertEquals(AppResult.Failure(AppError.Unknown("HTTP 502")), cities(http))
    }
}
