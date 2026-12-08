package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable

@Serializable
enum class PaymentStatus { REQUIRES_PAYMENT, PROCESSING, SUCCEEDED, FAILED, REFUNDED }

@Serializable
data class PaymentStatusDto(
    val bookingId: String,
    val paymentIntentId: String,
    val status: PaymentStatus,
    val failureReason: String? = null
)

/** Body of [com.techullurgy.notemyshow.common.api.ApiRoutes.Payments.SIMULATE]. */
@Serializable
data class SimulatePaymentRequest(val succeeded: Boolean)
