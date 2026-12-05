package com.techullurgy.notemyshow.feature.booking.domain

import com.techullurgy.notemyshow.core.result.AppResult

/**
 * Settles a payment intent without a real card. Used by the in-app test payment sheet on
 * platforms without a Stripe SDK (and in demo mode); the server only honours it in test mode.
 */
fun interface PaymentSimulator {
    suspend fun settle(paymentIntentId: String, succeeded: Boolean): AppResult<Unit>
}
