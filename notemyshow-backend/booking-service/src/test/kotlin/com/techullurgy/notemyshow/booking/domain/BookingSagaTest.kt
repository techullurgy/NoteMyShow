package com.techullurgy.notemyshow.booking.domain

import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.platform.error.DomainException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class BookingSagaTest {
    private val clock = FixedClock(Instant.parse("2026-12-05T10:00:00Z"))
    private val bookings = InMemoryBookings()
    private val seats = FakeSeatInventory()
    private val payments = FakePaymentGateway()
    private val notifier = RecordingNotifier()
    private val create = CreateBookingUseCase(bookings, seats, payments, BookingPolicy(8.minutes), clock) { "NMS1" }
    private val get = GetBookingUseCase(bookings, seats, payments, clock)
    private val cancel = CancelBookingUseCase(get, bookings, seats, payments)
    private val outcome = HandlePaymentOutcomeUseCase(bookings, seats, payments, notifier)

    @Test
    fun createHoldsSeatsPricesAndOpensAPayment() = runTest {
        val booking = create("u1", "u1@example.com", "s1", listOf("A1", "A2"))
        assertEquals(BookingStatus.PENDING_PAYMENT, booking.status)
        assertEquals(50_000, booking.price.ticketsMinor)
        assertEquals(6_000 + 1_080 + 50_000, booking.price.totalMinor) // 30/seat fee + 18% GST on fee
        assertEquals(clock.now + 8.minutes, booking.holdExpiresAt)
        assertEquals("pi_NMS1", booking.payment?.paymentIntentId)
    }

    @Test
    fun takenSeatsSurfaceAsSeatsUnavailable() = runTest {
        seats.rejectWith = listOf("A2")
        val error = assertFailsWith<DomainException.SeatsUnavailable> { create("u1", null, "s1", listOf("A1", "A2")) }
        assertEquals(listOf("A2"), error.seats)
        assertTrue(bookings.rows.isEmpty())
    }

    @Test
    fun paymentFailureCompensatesByReleasingSeats() = runTest {
        payments.failCreate = true
        assertFailsWith<IllegalStateException> { create("u1", null, "s1", listOf("A1")) }
        assertTrue(seats.held.isEmpty())
        assertEquals(1, seats.releases)
    }

    @Test
    fun rejectsTooManySeats() = runTest {
        assertFailsWith<DomainException.Validation> { create("u1", null, "s1", (1..11).map { "A$it" }) }
    }

    @Test
    fun successfulPaymentConfirmsSeatsOnceEvenIfReplayed() = runTest {
        create("u1", "u1@example.com", "s1", listOf("A1"))
        outcome("NMS1", "pi_NMS1", succeeded = true, reason = null)
        outcome("NMS1", "pi_NMS1", succeeded = true, reason = null)
        assertEquals(BookingStatus.CONFIRMED, bookings.rows.getValue("NMS1").status)
        assertEquals(setOf("A1"), seats.confirmed)
        assertEquals(listOf("confirmed:NMS1"), notifier.events)
    }

    @Test
    fun failedPaymentReleasesSeats() = runTest {
        create("u1", null, "s1", listOf("A1"))
        outcome("NMS1", "pi_NMS1", succeeded = false, reason = "Card declined")
        val booking = bookings.rows.getValue("NMS1")
        assertEquals(BookingStatus.FAILED, booking.status)
        assertEquals("Card declined", booking.failureReason)
        assertTrue(seats.held.isEmpty())
    }

    @Test
    fun latePaymentForLostSeatsIsRefunded() = runTest {
        create("u1", null, "s1", listOf("A1"))
        seats.confirmFails = true
        outcome("NMS1", "pi_NMS1", succeeded = true, reason = null)
        assertEquals(BookingStatus.FAILED, bookings.rows.getValue("NMS1").status)
        assertEquals(listOf("pi_NMS1"), payments.refunded)
    }

    @Test
    fun mismatchedPaymentIsRejected() = runTest {
        create("u1", null, "s1", listOf("A1"))
        assertFailsWith<DomainException.Conflict> { outcome("NMS1", "pi_other", succeeded = true, reason = null) }
    }

    @Test
    fun readingAnExpiredHoldExpiresItAndFreesSeats() = runTest {
        create("u1", null, "s1", listOf("A1"))
        clock.now = clock.now + 9.minutes
        val booking = get("u1", "NMS1")
        assertEquals(BookingStatus.EXPIRED, booking.status)
        assertTrue(seats.held.isEmpty())
        assertEquals(listOf("pi_NMS1"), payments.cancelled)
    }

    @Test
    fun otherUsersCannotSeeABooking() = runTest {
        create("u1", null, "s1", listOf("A1"))
        assertFailsWith<DomainException.NotFound> { get("u2", "NMS1") }
    }

    @Test
    fun cancellingFreesSeatsImmediately() = runTest {
        create("u1", null, "s1", listOf("A1"))
        assertEquals(BookingStatus.CANCELLED, cancel("u1", "NMS1").status)
        assertTrue(seats.held.isEmpty())
    }
}
