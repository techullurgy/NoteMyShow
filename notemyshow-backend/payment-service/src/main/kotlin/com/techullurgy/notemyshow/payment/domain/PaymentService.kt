package com.techullurgy.notemyshow.payment.domain

import com.techullurgy.notemyshow.common.events.InitiatePaymentCommand
import com.techullurgy.notemyshow.common.events.PaymentCompletedEvent
import com.techullurgy.notemyshow.payment.infrastructure.persistence.PaymentEntity
import com.techullurgy.notemyshow.payment.infrastructure.persistence.PaymentJpaRepository
import com.techullurgy.notemyshow.payment.infrastructure.persistence.PaymentStatus
import com.techullurgy.notemyshow.payment.infrastructure.stripe.StripePaymentAdapter
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PaymentService(
    private val repository: PaymentJpaRepository,
    private val stripePaymentAdapter: StripePaymentAdapter
) {

    fun initiatePayment(command: InitiatePaymentCommand): PaymentCompletedEvent {
        val paymentId = UUID.randomUUID().toString()
        val amountInCents = (command.amount * 100).toLong()
        val stripeIntentId = stripePaymentAdapter.createPaymentIntent(amountInCents, command.currency)

        val entity = PaymentEntity(
            id = paymentId,
            bookingId = command.bookingId,
            userId = command.userId,
            amount = command.amount,
            stripePaymentIntentId = stripeIntentId,
            status = PaymentStatus.SUCCESS
        )
        repository.save(entity)

        return PaymentCompletedEvent(
            bookingId = command.bookingId,
            paymentId = paymentId,
            transactionId = stripeIntentId,
            amount = command.amount
        )
    }

    fun verifyWebhook(payload: String, sigHeader: String?): Boolean {
        return if (sigHeader != null) stripePaymentAdapter.verifyWebhookSignature(payload, sigHeader) else true
    }
}
