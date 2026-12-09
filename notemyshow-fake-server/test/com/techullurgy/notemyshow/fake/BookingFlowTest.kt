package com.techullurgy.notemyshow.fake

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.*
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.todayIn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock

/** The booking SAGA end to end, over HTTP: lock seats, pay (simulated), confirm or fail, cancel. */
class BookingFlowTest {

    private suspend fun FakeServerHarness.tomorrowsShow(): ShowDto {
        val date = Clock.System.todayIn(TimeZone.of("Asia/Kolkata")).plus(DatePeriod(days = 1))
        val response = get("/api/v1/shows/movie/ember-run?cityId=chennai&date=$date")
        assertEquals(HttpStatusCode.OK, response.status, response.bodyAsText())
        return decode<List<TheatreShowsDto>>(response).flatMap { it.shows }.first()
    }

    private suspend fun FakeServerHarness.seats(showId: String): List<SeatLayoutCell.Seat> =
        decode<ShowSeatLayoutDto>(get("/api/v1/shows/$showId/seats")).layout.layout.filterIsInstance<SeatLayoutCell.Seat>()

    private suspend fun FakeServerHarness.book(token: String, showId: String, seats: List<String>) =
        post("/api/v1/bookings", encode(CreateBookingRequest(showId, seats)), token)

    @Test
    fun `paid booking is confirmed and its seats are booked`() = fakeServerTest {
        val session = signUp("asha@example.com", "+919876543210")
        val show = tomorrowsShow()
        val picked = seats(show.id).filter { it.state == SeatState.Available }.take(2).map { it.name }

        val created = book(session.accessToken, show.id, picked)
        assertEquals(HttpStatusCode.Created, created.status, created.bodyAsText())
        val booking = decode<BookingDto>(created)
        assertEquals(BookingStatus.PENDING_PAYMENT, booking.status)
        assertTrue(booking.id.matches(Regex("NMS[A-HJ-NP-Z2-9]{7}")))
        val payment = assertNotNull(booking.payment)
        assertTrue(payment.paymentIntentId.startsWith("pi_sim_"))

        // Locked seats are not available to anyone else meanwhile.
        val other = signUp("ravi@example.com", "+919876543211")
        val clash = book(other.accessToken, show.id, picked)
        assertEquals(HttpStatusCode.Conflict, clash.status)
        assertEquals("SEATS_UNAVAILABLE", clash.error().first)

        val simulate = post("/api/v1/payments/intents/${payment.paymentIntentId}/simulate", encode(SimulatePaymentRequest(true)), session.accessToken)
        assertEquals(HttpStatusCode.NoContent, simulate.status, simulate.bodyAsText())
        assertEquals("", simulate.bodyAsText())

        val confirmed = decode<BookingDto>(get("/api/v1/bookings/${booking.id}", session.accessToken))
        assertEquals(BookingStatus.CONFIRMED, confirmed.status)
        assertNull(confirmed.payment, "the client secret is only shown while the booking can be paid")
        val status = decode<PaymentStatusDto>(get("/api/v1/payments/booking/${booking.id}", session.accessToken))
        assertEquals(PaymentStatus.SUCCEEDED, status.status)
        assertTrue(seats(show.id).filter { it.name in picked }.all { it.state == SeatState.Booked })
        assertEquals(listOf(booking.id), decode<List<BookingDto>>(get("/api/v1/bookings", session.accessToken)).map { it.id })
        assertTrue(messages.any { it.destination == "asha@example.com" && "confirmed" in it.toString().lowercase() })

        // Someone else's booking is invisible.
        assertEquals(HttpStatusCode.NotFound, get("/api/v1/bookings/${booking.id}", other.accessToken).status)

        // Only a pending booking can be cancelled: a confirmed one comes back unchanged.
        val cancelled = post("/api/v1/bookings/${booking.id}/cancel", null, session.accessToken)
        assertEquals(HttpStatusCode.OK, cancelled.status, cancelled.bodyAsText())
        assertEquals(BookingStatus.CONFIRMED, decode<BookingDto>(cancelled).status)
    }

    @Test
    fun `cancelling a pending booking releases its seats`() = fakeServerTest {
        val session = signUp("asha@example.com", "+919876543210")
        val show = tomorrowsShow()
        val picked = seats(show.id).filter { it.state == SeatState.Available }.take(2).map { it.name }
        val booking = decode<BookingDto>(book(session.accessToken, show.id, picked))

        val cancelled = decode<BookingDto>(post("/api/v1/bookings/${booking.id}/cancel", null, session.accessToken))
        assertEquals(BookingStatus.CANCELLED, cancelled.status)
        assertEquals("Payment was not completed", cancelled.failureReason)
        val payment = decode<PaymentStatusDto>(get("/api/v1/payments/booking/${booking.id}", session.accessToken))
        assertEquals(PaymentStatus.FAILED to "Cancelled", payment.status to payment.failureReason)
        assertEquals(HttpStatusCode.Created, book(session.accessToken, show.id, picked).status, "the seats are free again")
    }

    @Test
    fun `declined payment fails the booking and frees the seats`() = fakeServerTest {
        val session = signUp("asha@example.com", "+919876543210")
        val show = tomorrowsShow()
        val picked = seats(show.id).filter { it.state == SeatState.Available }.take(1).map { it.name }
        val booking = decode<BookingDto>(book(session.accessToken, show.id, picked))

        val simulate = post("/api/v1/payments/intents/${booking.payment!!.paymentIntentId}/simulate", encode(SimulatePaymentRequest(false)), session.accessToken)
        assertEquals(HttpStatusCode.NoContent, simulate.status)

        val failed = decode<BookingDto>(get("/api/v1/bookings/${booking.id}", session.accessToken))
        assertEquals(BookingStatus.FAILED, failed.status)
        assertNotNull(failed.failureReason)
        assertTrue(seats(show.id).filter { it.name in picked }.all { it.state == SeatState.Available })
    }

    @Test
    fun `admin creates a show, a customer may not`() = fakeServerTest {
        val customer = signUp("asha@example.com", "+919876543210")
        val admin = signUp(ADMIN_EMAIL, "+919876543219")
        val theatre = decode<TheatreDetailsDto>(get("/api/v1/theatres/${tomorrowsShow().theatreId}"))
        val request = encode(
            CreateShowRequest("ember-run", theatre.theatre.id, theatre.screens.first().id, Clock.System.now().plus(kotlin.time.Duration.parse("30d")), "2D", "Tamil"),
        )

        val forbidden = post("/api/v1/shows", request, customer.accessToken)
        assertEquals(HttpStatusCode.Forbidden, forbidden.status)
        assertEquals("FORBIDDEN" to "Administrators only", forbidden.error())

        val created = post("/api/v1/shows", request, admin.accessToken)
        assertEquals(HttpStatusCode.Created, created.status, created.bodyAsText())
        assertEquals("ember-run", decode<ShowDto>(created).movieId)
    }
}
