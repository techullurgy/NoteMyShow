package com.techullurgy.notemyshow.booking.domain

import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.platform.error.DomainException
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

class FixedClock(var now: Instant) : Clock {
    override fun now(): Instant = now
}

class InMemoryBookings : BookingRepository {
    val rows = mutableMapOf<String, Booking>()
    override suspend fun save(booking: Booking) = booking.also { rows[it.id] = it }
    override suspend fun findById(id: String) = rows[id]
    override suspend fun forUser(userId: String, limit: Int) = rows.values.filter { it.userId == userId }.take(limit)
}

class FakeSeatInventory : SeatInventory {
    var rejectWith: List<String> = emptyList()
    var confirmFails = false
    val held = mutableSetOf<String>()
    val confirmed = mutableSetOf<String>()
    var releases = 0

    override suspend fun hold(showId: String, bookingId: String, seats: List<String>, ttl: Duration): SeatHold {
        if (rejectWith.isNotEmpty()) return SeatHold.Rejected(rejectWith)
        held += seats
        return SeatHold.Held(ticketsMinor = 25_000L * seats.size, currency = "INR")
    }

    override suspend fun confirm(showId: String, bookingId: String, seats: List<String>) {
        if (confirmFails) throw DomainException.SeatsUnavailable(seats)
        confirmed += seats
        held -= seats.toSet()
    }

    override suspend fun release(showId: String, bookingId: String, seats: List<String>) {
        releases++
        held -= seats.toSet()
    }
}

class FakePaymentGateway : PaymentGateway {
    var failCreate = false
    val cancelled = mutableListOf<String>()
    val refunded = mutableListOf<String>()

    override suspend fun createIntent(bookingId: String, userId: String, amountMinor: Long, currency: String): PaymentInitDto {
        if (failCreate) throw IllegalStateException("payment-service down")
        return PaymentInitDto("pi_$bookingId", "secret", "pk_test")
    }

    override suspend fun cancel(paymentIntentId: String) { cancelled += paymentIntentId }
    override suspend fun refund(paymentIntentId: String) { refunded += paymentIntentId }
}

class RecordingNotifier : BookingNotifier {
    val events = mutableListOf<String>()
    override suspend fun confirmed(booking: Booking) { events += "confirmed:${booking.id}" }
    override suspend fun failed(booking: Booking) { events += "failed:${booking.id}" }
}
