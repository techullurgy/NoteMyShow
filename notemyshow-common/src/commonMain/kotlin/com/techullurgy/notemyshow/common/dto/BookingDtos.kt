package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class CreateBookingRequest(
    val showId: String,
    val seats: List<String>
)

@Serializable
enum class BookingStatus { PENDING_PAYMENT, CONFIRMED, FAILED, CANCELLED, EXPIRED }

/** Everything a client needs to present the Stripe PaymentSheet. */
@Serializable
data class PaymentInitDto(
    val paymentIntentId: String,
    val clientSecret: String,
    val publishableKey: String
)

@Serializable
data class PriceBreakdownDto(
    val ticketsMinor: Long,
    val convenienceFeeMinor: Long,
    val taxesMinor: Long,
    val totalMinor: Long,
    val currency: String
)

@Serializable
data class BookingDto(
    val id: String,
    val userId: String,
    val showId: String,
    val seats: List<String>,
    val price: PriceBreakdownDto,
    val status: BookingStatus,
    val createdAt: Instant,
    val holdExpiresAt: Instant,
    val payment: PaymentInitDto? = null,
    val failureReason: String? = null
)
