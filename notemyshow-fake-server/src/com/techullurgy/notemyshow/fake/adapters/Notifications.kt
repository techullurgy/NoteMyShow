package com.techullurgy.notemyshow.fake.adapters

import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.notification.domain.Message
import com.techullurgy.notemyshow.notification.domain.NotificationSender
import com.techullurgy.notemyshow.payment.domain.PaymentProvider
import com.techullurgy.notemyshow.payment.domain.ProviderIntent
import com.techullurgy.notemyshow.payment.domain.ProviderOutcome
import org.slf4j.LoggerFactory
import java.util.UUID

/** A message a fake sender delivered; tests read OTP codes from these. */
data class SentMessage(val channel: OtpChannel, val destination: String, val message: Message)

/**
 * notification-service's development sender: messages go to the log, which is where local OTP codes
 * show up (same logger names and line format). [onSent] lets tests and tools see them too.
 */
class LoggingNotificationSender(override val channel: OtpChannel, private val onSent: (SentMessage) -> Unit) : NotificationSender {
    private val log = LoggerFactory.getLogger("notifications.${channel.name.lowercase()}")

    override suspend fun send(destination: String, message: Message) {
        log.info("to={} subject=\"{}\" body=\"{}\"", destination, message.subject, message.body)
        onSent(SentMessage(channel, destination, message))
    }
}

/** Copy of payment-service's SimulatedPaymentProvider (the default `PAYMENTS_PROVIDER=simulated`). */
class SimulatedPaymentProvider : PaymentProvider {
    override val publishableKey: String = "pk_test_simulated"

    override suspend fun createIntent(bookingId: String, amountMinor: Long, currency: String): ProviderIntent {
        val id = "pi_sim_" + UUID.randomUUID().toString().replace("-", "").take(20)
        return ProviderIntent(id, "${id}_secret_simulated")
    }

    override suspend fun cancel(paymentIntentId: String) = Unit
    override suspend fun refund(paymentIntentId: String) = Unit
    override fun parseWebhook(payload: String, signature: String?): ProviderOutcome? = null
    override suspend fun simulate(paymentIntentId: String, succeed: Boolean) =
        ProviderOutcome(paymentIntentId, succeed, if (succeed) null else "Your bank declined the payment")
}
