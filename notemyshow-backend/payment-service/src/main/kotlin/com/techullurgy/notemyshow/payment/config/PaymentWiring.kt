package com.techullurgy.notemyshow.payment.config

import com.techullurgy.notemyshow.payment.data.BookingOutcomeClient
import com.techullurgy.notemyshow.payment.data.PostgresPaymentRepository
import com.techullurgy.notemyshow.payment.data.SimulatedPaymentProvider
import com.techullurgy.notemyshow.payment.data.StripePaymentProvider
import com.techullurgy.notemyshow.payment.domain.*
import com.techullurgy.notemyshow.platform.client.InternalClientFactory
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import kotlin.time.Clock

/**
 * @property provider `stripe` for real Stripe (test or live keys) or `simulated` for keyless local runs.
 * @property testMode enables the simulate endpoint; must be false with live keys.
 */
@ConfigurationProperties("nms.payments")
data class PaymentProperties(
    val provider: String = "simulated",
    val testMode: Boolean = true,
    val stripeSecretKey: String = "",
    val stripePublishableKey: String = "",
    val stripeWebhookSecret: String = "",
    val bookingServiceUrl: String = "http://localhost:8086",
)

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PaymentProperties::class)
class PaymentWiring {
    @Bean
    fun paymentProvider(p: PaymentProperties): PaymentProvider = when (p.provider.lowercase()) {
        "stripe" -> {
            check(p.stripeSecretKey.isNotBlank()) { "nms.payments.stripe-secret-key is required for the stripe provider" }
            check(!p.testMode || p.stripeSecretKey.startsWith("sk_test_")) { "Test mode must not run with live Stripe keys" }
            StripePaymentProvider(p.stripeSecretKey, p.stripePublishableKey, p.stripeWebhookSecret)
        }
        else -> SimulatedPaymentProvider()
    }

    @Bean fun paymentRepository(t: R2dbcEntityTemplate): PaymentRepository = PostgresPaymentRepository(t)
    @Bean fun paymentOutcomeSink(c: InternalClientFactory, p: PaymentProperties): PaymentOutcomeSink =
        BookingOutcomeClient(c.create(p.bookingServiceUrl))
    @Bean fun paymentSettings(p: PaymentProperties) = PaymentSettings(p.testMode)

    @Bean fun createPaymentIntent(r: PaymentRepository, p: PaymentProvider, clock: Clock) = CreatePaymentIntentUseCase(r, p, clock)
    @Bean fun settlePayment(r: PaymentRepository, s: PaymentOutcomeSink) = SettlePaymentUseCase(r, s)
    @Bean fun handleWebhook(p: PaymentProvider, s: SettlePaymentUseCase) = HandleWebhookUseCase(p, s)
    @Bean fun simulatePayment(r: PaymentRepository, p: PaymentProvider, s: SettlePaymentUseCase, settings: PaymentSettings) =
        SimulatePaymentUseCase(r, p, s, settings)
    @Bean fun cancelPayment(r: PaymentRepository, p: PaymentProvider) = CancelPaymentUseCase(r, p)
    @Bean fun refundPayment(r: PaymentRepository, p: PaymentProvider) = RefundPaymentUseCase(r, p)
    @Bean fun paymentStatus(r: PaymentRepository) = GetPaymentStatusUseCase(r)
}
