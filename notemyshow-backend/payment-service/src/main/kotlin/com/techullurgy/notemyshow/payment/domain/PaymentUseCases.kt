package com.techullurgy.notemyshow.payment.domain

import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.common.dto.PaymentStatus
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.platform.error.ensure
import kotlin.time.Clock

/** One intent per booking: retries of the same SAGA step get the same intent back. */
class CreatePaymentIntentUseCase(
    private val payments: PaymentRepository,
    private val provider: PaymentProvider,
    private val clock: Clock,
) {
    suspend operator fun invoke(bookingId: String, userId: String, amountMinor: Long, currency: String): PaymentInitDto {
        ensure(amountMinor > 0, "amountMinor") { "Amount must be positive" }
        val payment = payments.findByBooking(bookingId) ?: run {
            val intent = provider.createIntent(bookingId, amountMinor, currency)
            payments.insert(
                Payment(intent.id, bookingId, userId, amountMinor, currency, intent.clientSecret, PaymentStatus.REQUIRES_PAYMENT, clock.now()),
            )
        }
        return PaymentInitDto(payment.paymentIntentId, payment.clientSecret, provider.publishableKey)
    }
}

/**
 * Applies a provider outcome once. booking-service hears about it *before* the payment is marked
 * settled: if that report fails, the webhook is retried and nothing is lost (the receiver is idempotent).
 */
class SettlePaymentUseCase(private val payments: PaymentRepository, private val sink: PaymentOutcomeSink) {
    suspend operator fun invoke(outcome: ProviderOutcome) {
        val payment = payments.findByIntent(outcome.paymentIntentId) ?: throw DomainException.NotFound("Payment ${outcome.paymentIntentId}")
        if (payment.isSettled) return
        val settled = payment.copy(
            status = if (outcome.succeeded) PaymentStatus.SUCCEEDED else PaymentStatus.FAILED,
            failureReason = outcome.failureReason,
        )
        sink.report(settled)
        payments.update(settled)
    }
}

class HandleWebhookUseCase(private val provider: PaymentProvider, private val settle: SettlePaymentUseCase) {
    suspend operator fun invoke(payload: String, signature: String?) {
        val outcome = try {
            provider.parseWebhook(payload, signature)
        } catch (e: IllegalArgumentException) {
            throw DomainException.Unauthorized("Invalid webhook signature")
        } ?: return
        settle(outcome)
    }
}

/** Lets clients without a card UI finish a test-mode payment. Disabled outside test mode. */
class SimulatePaymentUseCase(
    private val payments: PaymentRepository,
    private val provider: PaymentProvider,
    private val settle: SettlePaymentUseCase,
    private val settings: PaymentSettings,
) {
    suspend operator fun invoke(userId: String, paymentIntentId: String, succeed: Boolean) {
        if (!settings.testMode) throw DomainException.Forbidden("Payment simulation is only available in test mode")
        val payment = payments.findByIntent(paymentIntentId)?.takeIf { it.userId == userId }
            ?: throw DomainException.NotFound("Payment $paymentIntentId")
        if (payment.isSettled) return
        settle(provider.simulate(paymentIntentId, succeed))
    }
}

class CancelPaymentUseCase(private val payments: PaymentRepository, private val provider: PaymentProvider) {
    suspend operator fun invoke(paymentIntentId: String) {
        val payment = payments.findByIntent(paymentIntentId) ?: return
        if (payment.isSettled) return
        provider.cancel(paymentIntentId)
        payments.update(payment.copy(status = PaymentStatus.FAILED, failureReason = "Cancelled"))
    }
}

class RefundPaymentUseCase(private val payments: PaymentRepository, private val provider: PaymentProvider) {
    suspend operator fun invoke(paymentIntentId: String) {
        val payment = payments.findByIntent(paymentIntentId) ?: throw DomainException.NotFound("Payment $paymentIntentId")
        if (payment.status != PaymentStatus.SUCCEEDED) return
        provider.refund(paymentIntentId)
        payments.update(payment.copy(status = PaymentStatus.REFUNDED))
    }
}

class GetPaymentStatusUseCase(private val payments: PaymentRepository) {
    suspend operator fun invoke(userId: String, bookingId: String): Payment =
        payments.findByBooking(bookingId)?.takeIf { it.userId == userId } ?: throw DomainException.NotFound("Payment for $bookingId")
}
