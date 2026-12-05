package com.techullurgy.notemyshow.booking.domain

import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.platform.error.DomainException
import kotlin.time.Clock

/** Reads a booking for its owner, settling an expired hold on the way (seats released, intent cancelled). */
class GetBookingUseCase(
    private val bookings: BookingRepository,
    private val seats: SeatInventory,
    private val payments: PaymentGateway,
    private val clock: Clock,
) {
    suspend operator fun invoke(userId: String, bookingId: String): Booking {
        val booking = bookings.findById(bookingId)?.takeIf { it.userId == userId }
            ?: throw DomainException.NotFound("Booking $bookingId")
        if (!booking.holdExpired(clock.now())) return booking
        seats.release(booking.showId, booking.id, booking.seats)
        booking.payment?.let { runCatching { payments.cancel(it.paymentIntentId) } }
        return bookings.save(booking.copy(status = BookingStatus.EXPIRED, failureReason = "Seat hold expired"))
    }
}

class ListBookingsUseCase(private val bookings: BookingRepository) {
    suspend operator fun invoke(userId: String): List<Booking> = bookings.forUser(userId, limit = 50)
}

/** The user walked away from checkout: free the seats straight away instead of waiting for the TTL. */
class CancelBookingUseCase(
    private val getBooking: GetBookingUseCase,
    private val bookings: BookingRepository,
    private val seats: SeatInventory,
    private val payments: PaymentGateway,
) {
    suspend operator fun invoke(userId: String, bookingId: String): Booking {
        val booking = getBooking(userId, bookingId)
        if (!booking.isPending) return booking
        seats.release(booking.showId, booking.id, booking.seats)
        booking.payment?.let { runCatching { payments.cancel(it.paymentIntentId) } }
        return bookings.save(booking.copy(status = BookingStatus.CANCELLED, failureReason = "Payment was not completed"))
    }
}

/**
 * Last SAGA step, driven by payment-service. Idempotent: replays of the same outcome are no-ops.
 * A payment that lands after the hold lapsed still wins the seats if they are free; otherwise the
 * money goes back.
 */
class HandlePaymentOutcomeUseCase(
    private val bookings: BookingRepository,
    private val seats: SeatInventory,
    private val payments: PaymentGateway,
    private val notifier: BookingNotifier,
) {
    suspend operator fun invoke(bookingId: String, paymentIntentId: String, succeeded: Boolean, reason: String?) {
        val booking = bookings.findById(bookingId) ?: throw DomainException.NotFound("Booking $bookingId")
        if (booking.payment?.paymentIntentId != paymentIntentId) throw DomainException.Conflict("Payment does not match booking")
        if (booking.status == BookingStatus.CONFIRMED || booking.status == BookingStatus.FAILED) return

        if (!succeeded) {
            if (!booking.isPending) return
            seats.release(booking.showId, booking.id, booking.seats)
            notifier.failed(bookings.save(booking.copy(status = BookingStatus.FAILED, failureReason = reason ?: "Payment failed")))
            return
        }

        val updated = try {
            seats.confirm(booking.showId, booking.id, booking.seats)
            booking.copy(status = BookingStatus.CONFIRMED, failureReason = null)
        } catch (lost: DomainException.SeatsUnavailable) {
            payments.refund(paymentIntentId)
            booking.copy(status = BookingStatus.FAILED, failureReason = "Seats were released before payment completed. You've been refunded.")
        }
        val saved = bookings.save(updated)
        if (saved.status == BookingStatus.CONFIRMED) notifier.confirmed(saved) else notifier.failed(saved)
    }
}
