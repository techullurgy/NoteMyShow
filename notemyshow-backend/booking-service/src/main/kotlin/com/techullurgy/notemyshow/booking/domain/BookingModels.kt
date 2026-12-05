package com.techullurgy.notemyshow.booking.domain

import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.common.dto.PriceBreakdownDto
import kotlin.time.Duration
import kotlin.time.Instant

data class Booking(
    val id: String,
    val userId: String,
    val contactEmail: String?,
    val showId: String,
    val seats: List<String>,
    val price: PriceBreakdownDto,
    val status: BookingStatus,
    val createdAt: Instant,
    val holdExpiresAt: Instant,
    val payment: PaymentInitDto?,
    val failureReason: String? = null,
) {
    val isPending: Boolean get() = status == BookingStatus.PENDING_PAYMENT
    fun holdExpired(now: Instant): Boolean = isPending && now > holdExpiresAt
}

data class BookingPolicy(val hold: Duration)

/** Result of asking show-service to hold seats. */
sealed interface SeatHold {
    data class Held(val ticketsMinor: Long, val currency: String) : SeatHold
    data class Rejected(val unavailable: List<String>) : SeatHold
}

interface BookingRepository {
    suspend fun save(booking: Booking): Booking
    suspend fun findById(id: String): Booking?
    suspend fun forUser(userId: String, limit: Int): List<Booking>
}

/** show-service, seen from the SAGA. */
interface SeatInventory {
    suspend fun hold(showId: String, bookingId: String, seats: List<String>, ttl: Duration): SeatHold
    /** Throws [com.techullurgy.notemyshow.platform.error.DomainException.SeatsUnavailable] if seats were lost. */
    suspend fun confirm(showId: String, bookingId: String, seats: List<String>)
    suspend fun release(showId: String, bookingId: String, seats: List<String>)
}

/** payment-service, seen from the SAGA. */
interface PaymentGateway {
    suspend fun createIntent(bookingId: String, userId: String, amountMinor: Long, currency: String): PaymentInitDto
    suspend fun cancel(paymentIntentId: String)
    suspend fun refund(paymentIntentId: String)
}

interface BookingNotifier {
    suspend fun confirmed(booking: Booking)
    suspend fun failed(booking: Booking)
}
