package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable
import kotlin.time.Instant

/* Service-to-service contracts used by the booking SAGA. */

@Serializable
data class SeatLockCommand(val bookingId: String, val seats: List<String>, val ttlSeconds: Long)

@Serializable
data class SeatLockResult(
    val locked: Boolean,
    val priceMinor: Long,
    val currency: String,
    val unavailableSeats: List<String> = emptyList()
)

@Serializable
data class SeatReleaseCommand(val bookingId: String, val seats: List<String>)

@Serializable
data class CreatePaymentIntentCommand(
    val bookingId: String,
    val userId: String,
    val amountMinor: Long,
    val currency: String
)

@Serializable
data class PaymentOutcomeEvent(
    val bookingId: String,
    val paymentIntentId: String,
    val succeeded: Boolean,
    val failureReason: String? = null
)

@Serializable
data class ShowSnapshotDto(
    val showId: String,
    val movieId: String,
    val theatreId: String,
    val startsAt: Instant
)

@Serializable
enum class NotificationTemplate { OTP_CODE, BOOKING_CONFIRMED, BOOKING_FAILED }

@Serializable
data class NotificationCommand(
    val channel: OtpChannel,
    val destination: String,
    val template: NotificationTemplate,
    val params: Map<String, String> = emptyMap(),
    val userId: String? = null
)

/** auth-service → user-service: creates the profile that owns name, contact details and flags. */
@Serializable
data class CreateUserCommand(val name: String, val email: String, val phone: String)

/** auth-service → user-service: records a contact channel proven by a one-time code. */
@Serializable
data class MarkVerifiedCommand(val channel: OtpChannel)
