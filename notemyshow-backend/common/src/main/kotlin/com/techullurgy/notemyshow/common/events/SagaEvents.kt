package com.techullurgy.notemyshow.common.events

import kotlinx.serialization.Serializable

@Serializable
data class BookingCreatedEvent(
    val bookingId: String,
    val userId: String,
    val showId: String,
    val seatNumbers: List<String>,
    val totalAmount: Double
)

@Serializable
data class LockSeatsCommand(
    val bookingId: String,
    val showId: String,
    val seatNumbers: List<String>
)

@Serializable
data class SeatLockedEvent(
    val bookingId: String,
    val showId: String,
    val seatNumbers: List<String>
)

@Serializable
data class SeatLockFailedEvent(
    val bookingId: String,
    val showId: String,
    val reason: String
)

@Serializable
data class InitiatePaymentCommand(
    val bookingId: String,
    val userId: String,
    val amount: Double,
    val currency: String = "USD"
)

@Serializable
data class PaymentCompletedEvent(
    val bookingId: String,
    val paymentId: String,
    val transactionId: String,
    val amount: Double
)

@Serializable
data class PaymentFailedEvent(
    val bookingId: String,
    val reason: String
)

@Serializable
data class UnlockSeatsCommand(
    val bookingId: String,
    val showId: String,
    val seatNumbers: List<String>
)

@Serializable
data class RefundPaymentCommand(
    val bookingId: String,
    val paymentId: String,
    val amount: Double
)

@Serializable
data class BookingCompletedEvent(
    val bookingId: String,
    val userId: String,
    val movieTitle: String,
    val showTime: String,
    val seatNumbers: List<String>,
    val totalAmount: Double
)

@Serializable
data class BookingCancelledEvent(
    val bookingId: String,
    val reason: String
)
