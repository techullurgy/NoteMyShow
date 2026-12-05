package com.techullurgy.notemyshow.payment.domain

import com.techullurgy.notemyshow.common.dto.PaymentStatus
import kotlin.time.Instant

data class Payment(
    val paymentIntentId: String,
    val bookingId: String,
    val userId: String,
    val amountMinor: Long,
    val currency: String,
    val clientSecret: String,
    val status: PaymentStatus,
    val createdAt: Instant,
    val failureReason: String? = null,
) {
    val isSettled: Boolean get() = status == PaymentStatus.SUCCEEDED || status == PaymentStatus.FAILED || status == PaymentStatus.REFUNDED
}

data class ProviderIntent(val id: String, val clientSecret: String)

/** What a provider tells us about an intent, from a webhook or a direct call. */
data class ProviderOutcome(val paymentIntentId: String, val succeeded: Boolean, val failureReason: String? = null)

/** Stripe (or a stand-in) behind one interface. */
interface PaymentProvider {
    val publishableKey: String
    suspend fun createIntent(bookingId: String, amountMinor: Long, currency: String): ProviderIntent
    suspend fun cancel(paymentIntentId: String)
    suspend fun refund(paymentIntentId: String)

    /** Verifies the signature; null for events we do not care about. Throws on a bad signature. */
    fun parseWebhook(payload: String, signature: String?): ProviderOutcome?

    /** Test mode only: pays (or declines) an intent with a provider test card. */
    suspend fun simulate(paymentIntentId: String, succeed: Boolean): ProviderOutcome
}

interface PaymentRepository {
    suspend fun insert(payment: Payment): Payment
    suspend fun update(payment: Payment): Payment
    suspend fun findByIntent(paymentIntentId: String): Payment?
    suspend fun findByBooking(bookingId: String): Payment?
}

/** Tells booking-service how a payment ended (the SAGA's reply channel). */
fun interface PaymentOutcomeSink {
    suspend fun report(payment: Payment)
}

data class PaymentSettings(val testMode: Boolean)
