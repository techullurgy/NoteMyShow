package com.techullurgy.notemyshow.booking.domain

import com.techullurgy.notemyshow.common.core.BookingPricing
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.platform.error.ensure
import kotlin.time.Clock

/**
 * Starts the booking SAGA: hold seats → price → payment intent → PENDING_PAYMENT.
 * Any failure after the hold compensates by releasing the seats, so nothing stays blocked.
 */
class CreateBookingUseCase(
    private val bookings: BookingRepository,
    private val seats: SeatInventory,
    private val payments: PaymentGateway,
    private val policy: BookingPolicy,
    private val clock: Clock,
    private val ids: () -> String,
) {
    suspend operator fun invoke(userId: String, contactEmail: String?, showId: String, requested: List<String>): Booking {
        val wanted = requested.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        ensure(wanted.size in 1..SeatLayoutRules.MAX_SEATS_PER_BOOKING, "seats") {
            "Pick between 1 and ${SeatLayoutRules.MAX_SEATS_PER_BOOKING} seats"
        }
        val bookingId = ids()
        val hold = seats.hold(showId, bookingId, wanted, policy.hold)
        if (hold is SeatHold.Rejected) throw DomainException.SeatsUnavailable(hold.unavailable)
        hold as SeatHold.Held

        return try {
            val price = BookingPricing.breakdown(hold.ticketsMinor, wanted.size, hold.currency)
            val payment = payments.createIntent(bookingId, userId, price.totalMinor, price.currency)
            val now = clock.now()
            bookings.save(
                Booking(
                    id = bookingId,
                    userId = userId,
                    contactEmail = contactEmail,
                    showId = showId,
                    seats = wanted,
                    price = price,
                    status = BookingStatus.PENDING_PAYMENT,
                    createdAt = now,
                    holdExpiresAt = now + policy.hold,
                    payment = payment,
                ),
            )
        } catch (failure: Exception) {
            seats.release(showId, bookingId, wanted)
            throw failure
        }
    }
}
