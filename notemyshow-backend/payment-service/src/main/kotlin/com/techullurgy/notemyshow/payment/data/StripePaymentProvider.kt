package com.techullurgy.notemyshow.payment.data

import com.stripe.StripeClient
import com.stripe.exception.CardException
import com.stripe.exception.SignatureVerificationException
import com.stripe.model.PaymentIntent
import com.stripe.net.RequestOptions
import com.stripe.net.Webhook
import com.stripe.param.PaymentIntentConfirmParams
import com.stripe.param.PaymentIntentCreateParams
import com.stripe.param.RefundCreateParams
import com.techullurgy.notemyshow.payment.domain.PaymentProvider
import com.techullurgy.notemyshow.payment.domain.ProviderIntent
import com.techullurgy.notemyshow.payment.domain.ProviderOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** stripe-java is blocking, so every call hops to the IO dispatcher. */
class StripePaymentProvider(
    secretKey: String,
    override val publishableKey: String,
    private val webhookSecret: String,
) : PaymentProvider {

    private val stripe = StripeClient(secretKey)

    override suspend fun createIntent(bookingId: String, amountMinor: Long, currency: String): ProviderIntent = io {
        val params = PaymentIntentCreateParams.builder()
            .setAmount(amountMinor)
            .setCurrency(currency.lowercase())
            .putMetadata("bookingId", bookingId)
            .setAutomaticPaymentMethods(PaymentIntentCreateParams.AutomaticPaymentMethods.builder().setEnabled(true).build())
            .build()
        // Idempotency key: a retried SAGA step never creates a second charge.
        val intent = stripe.v1().paymentIntents().create(params, RequestOptions.builder().setIdempotencyKey("booking-$bookingId").build())
        ProviderIntent(intent.id, intent.clientSecret)
    }

    override suspend fun cancel(paymentIntentId: String) {
        io { stripe.v1().paymentIntents().cancel(paymentIntentId) }
    }

    override suspend fun refund(paymentIntentId: String) {
        io { stripe.v1().refunds().create(RefundCreateParams.builder().setPaymentIntent(paymentIntentId).build()) }
    }

    override fun parseWebhook(payload: String, signature: String?): ProviderOutcome? {
        val event = try {
            Webhook.constructEvent(payload, signature.orEmpty(), webhookSecret)
        } catch (e: SignatureVerificationException) {
            throw IllegalArgumentException("Bad Stripe signature", e)
        }
        val intent = event.dataObjectDeserializer.`object`.orElse(null) as? PaymentIntent ?: return null
        return when (event.type) {
            "payment_intent.succeeded" -> ProviderOutcome(intent.id, succeeded = true)
            "payment_intent.payment_failed", "payment_intent.canceled" ->
                ProviderOutcome(intent.id, succeeded = false, failureReason = intent.lastPaymentError?.message ?: "Payment failed")
            else -> null
        }
    }

    /** Uses Stripe's own test cards, so the whole path (incl. webhooks) behaves like production. */
    override suspend fun simulate(paymentIntentId: String, succeed: Boolean): ProviderOutcome = io {
        val card = if (succeed) "pm_card_visa" else "pm_card_chargeDeclined"
        try {
            val intent = stripe.v1().paymentIntents().confirm(
                paymentIntentId,
                PaymentIntentConfirmParams.builder().setPaymentMethod(card).setReturnUrl("https://notemyshow.app/payments/return").build(),
            )
            ProviderOutcome(intent.id, intent.status == "succeeded", intent.lastPaymentError?.message)
        } catch (declined: CardException) {
            ProviderOutcome(paymentIntentId, succeeded = false, failureReason = declined.stripeError?.message ?: "Your card was declined")
        }
    }

    private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) { block() }
}
