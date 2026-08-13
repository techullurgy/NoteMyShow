package com.techullurgy.notemyshow.payment

import com.techullurgy.notemyshow.common.events.InitiatePaymentCommand
import com.techullurgy.notemyshow.payment.domain.PaymentService
import com.techullurgy.notemyshow.payment.infrastructure.persistence.PaymentEntity
import com.techullurgy.notemyshow.payment.infrastructure.persistence.PaymentJpaRepository
import com.techullurgy.notemyshow.payment.infrastructure.persistence.PaymentStatus
import com.techullurgy.notemyshow.payment.infrastructure.stripe.StripePaymentAdapter
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class PaymentServiceTest {

    @Mock
    private lateinit var paymentRepository: PaymentJpaRepository

    @Mock
    private lateinit var stripePaymentAdapter: StripePaymentAdapter

    private lateinit var paymentService: PaymentService

    @BeforeEach
    fun setUp() {
        paymentService = PaymentService(paymentRepository, stripePaymentAdapter)
    }

    @Test
    fun `initiatePayment successfully calls Stripe layer and persists payment entity`() {
        val command = InitiatePaymentCommand(
            bookingId = "bk_5001",
            userId = "usr_1001",
            amount = 60.0,
            currency = "USD"
        )
        val mockStripeIntentId = "pi_stripe_test_12345"

        `when`(stripePaymentAdapter.createPaymentIntent(6000L, "USD")).thenReturn(mockStripeIntentId)

        val result = paymentService.initiatePayment(command)

        // Verify Stripe adapter call
        verify(stripePaymentAdapter, times(1)).createPaymentIntent(6000L, "USD")

        // Verify repository save call
        val entityCaptor = ArgumentCaptor.forClass(PaymentEntity::class.java)
        verify(paymentRepository, times(1)).save(entityCaptor.capture())

        val savedEntity = entityCaptor.value
        assertEquals("bk_5001", savedEntity.bookingId)
        assertEquals("usr_1001", savedEntity.userId)
        assertEquals(60.0, savedEntity.amount)
        assertEquals(mockStripeIntentId, savedEntity.stripePaymentIntentId)
        assertEquals(PaymentStatus.SUCCESS, savedEntity.status)

        // Verify returned event
        assertEquals("bk_5001", result.bookingId)
        assertEquals(mockStripeIntentId, result.transactionId)
        assertEquals(60.0, result.amount)
        assertNotNull(result.paymentId)
    }

    @Test
    fun `verifyWebhook delegates to Stripe layer when signature header is present`() {
        val payload = """{"type":"payment_intent.succeeded"}"""
        val sigHeader = "t=12345,v1=abcdef"

        `when`(stripePaymentAdapter.verifyWebhookSignature(payload, sigHeader)).thenReturn(true)

        val isValid = paymentService.verifyWebhook(payload, sigHeader)

        assertTrue(isValid)
        verify(stripePaymentAdapter, times(1)).verifyWebhookSignature(payload, sigHeader)
    }

    @Test
    fun `verifyWebhook returns false when Stripe signature verification fails`() {
        val payload = """{"type":"payment_intent.payment_failed"}"""
        val invalidSig = "bad_signature"

        `when`(stripePaymentAdapter.verifyWebhookSignature(payload, invalidSig)).thenReturn(false)

        val isValid = paymentService.verifyWebhook(payload, invalidSig)

        assertFalse(isValid)
        verify(stripePaymentAdapter, times(1)).verifyWebhookSignature(payload, invalidSig)
    }

    @Test
    fun `verifyWebhook returns true when signature header is null`() {
        val payload = """{"type":"payment_intent.succeeded"}"""

        val isValid = paymentService.verifyWebhook(payload, null)

        assertTrue(isValid)
        verify(stripePaymentAdapter, never()).verifyWebhookSignature(any(String::class.java) ?: "", any(String::class.java) ?: "")
    }
}
