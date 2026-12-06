package com.techullurgy.notemyshow.feature.booking.data

import com.techullurgy.notemyshow.common.core.BookingPricing
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.core.format.AppClock
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.storage.SessionStore
import com.techullurgy.notemyshow.feature.booking.domain.BookingRepository
import com.techullurgy.notemyshow.feature.booking.domain.PaymentSimulator
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoSeatLedger
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.minutes

/** In-memory booking SAGA: lock → simulated payment webhook → confirm or fail. */
class DemoBookingRepository(
    private val shows: ShowRepository,
    private val ledger: DemoSeatLedger,
    private val sessionStore: SessionStore,
    private val clock: AppClock,
) : BookingRepository, PaymentSimulator {

    private val bookings = mutableMapOf<String, BookingDto>()
    private var counter = 1

    override suspend fun create(showId: String, seats: List<String>): AppResult<BookingDto> {
        val layout = when (val result = shows.seatLayout(showId)) {
            is AppResult.Success -> result.value.layout
            is AppResult.Failure -> return result
        }
        val taken = SeatLayoutRules.unavailable(seats, layout.layout)
        if (taken.isNotEmpty()) return AppResult.Failure(AppError.SeatsUnavailable(taken))

        val tickets = SeatLayoutRules.priceOf(seats, layout.layout, layout.sections)
        val id = "NMS${(100_000 + counter++)}"
        val now = clock.now()
        val booking = BookingDto(
            id = id,
            userId = sessionStore.session.value?.user?.id ?: "guest",
            showId = showId,
            seats = seats,
            price = BookingPricing.breakdown(tickets, seats.size),
            status = BookingStatus.PENDING_PAYMENT,
            createdAt = now,
            holdExpiresAt = now + 8.minutes,
            payment = PaymentInitDto("pi_demo_$id", "demo_secret_$id", "pk_test_demo"),
        )
        bookings[id] = booking
        return AppResult.Success(booking)
    }

    override suspend fun get(bookingId: String): AppResult<BookingDto> {
        delay(600)
        val booking = bookings[bookingId] ?: return AppResult.Failure(AppError.NotFound)
        if (booking.status == BookingStatus.PENDING_PAYMENT && clock.now() > booking.holdExpiresAt) {
            return AppResult.Success(booking.copy(status = BookingStatus.EXPIRED).also { bookings[bookingId] = it })
        }
        return AppResult.Success(booking)
    }

    /** Plays the role of the Stripe webhook hitting the payment service. */
    override suspend fun settle(paymentIntentId: String, succeeded: Boolean): AppResult<Unit> {
        val booking = bookings.values.firstOrNull { it.payment?.paymentIntentId == paymentIntentId }
            ?: return AppResult.Failure(AppError.NotFound)
        // Replays are no-ops, like the server's idempotent webhook handling.
        if (booking.status != BookingStatus.PENDING_PAYMENT) return AppResult.Success(Unit)
        bookings[booking.id] = when {
            !succeeded -> booking.copy(status = BookingStatus.FAILED, failureReason = "Your bank declined the payment")
            // Another booking won these seats while this one was paying: the server refunds.
            ledger.booked(booking.showId).any { it in booking.seats } ->
                booking.copy(status = BookingStatus.FAILED, failureReason = "Those seats were just taken. Your payment will be refunded.")
            else -> {
                ledger.book(booking.showId, booking.seats)
                booking.copy(status = BookingStatus.CONFIRMED)
            }
        }
        return AppResult.Success(Unit)
    }

    /** Only a pending booking can be abandoned; anything final is returned unchanged. */
    override suspend fun cancel(bookingId: String): AppResult<BookingDto> {
        val booking = bookings[bookingId] ?: return AppResult.Failure(AppError.NotFound)
        if (booking.status != BookingStatus.PENDING_PAYMENT) return AppResult.Success(booking)
        val cancelled = booking.copy(status = BookingStatus.CANCELLED, failureReason = "Payment was not completed")
        bookings[bookingId] = cancelled
        return AppResult.Success(cancelled)
    }
}
