package com.techullurgy.notemyshow.payment.domain

import com.techullurgy.notemyshow.common.dto.PaymentStatus
import com.techullurgy.notemyshow.payment.data.SimulatedPaymentProvider
import com.techullurgy.notemyshow.platform.error.DomainException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Clock

class PaymentUseCasesTest {
    private val payments = object : PaymentRepository {
        val rows = mutableMapOf<String, Payment>()
        override suspend fun insert(payment: Payment) = payment.also { rows[it.paymentIntentId] = it }
        override suspend fun update(payment: Payment) = payment.also { rows[it.paymentIntentId] = it }
        override suspend fun findByIntent(paymentIntentId: String) = rows[paymentIntentId]
        override suspend fun findByBooking(bookingId: String) = rows.values.firstOrNull { it.bookingId == bookingId }
    }
    private val reported = mutableListOf<Payment>()
    private val provider = SimulatedPaymentProvider()
    private val create = CreatePaymentIntentUseCase(payments, provider, Clock.System)
    private val settle = SettlePaymentUseCase(payments) { reported += it }

    @Test
    fun oneIntentPerBooking() = runTest {
        val first = create("NMS1", "u1", 85_620, "INR")
        val retry = create("NMS1", "u1", 85_620, "INR")
        assertEquals(first, retry)
        assertEquals(1, payments.rows.size)
    }

    @Test
    fun settlingIsIdempotentAndReportedOnce() = runTest {
        val intent = create("NMS1", "u1", 85_620, "INR").paymentIntentId
        val simulate = SimulatePaymentUseCase(payments, provider, settle, PaymentSettings(testMode = true))
        simulate("u1", intent, succeed = true)
        simulate("u1", intent, succeed = false)
        assertEquals(PaymentStatus.SUCCEEDED, payments.rows.getValue(intent).status)
        assertEquals(1, reported.size)
    }

    @Test
    fun simulationIsOffOutsideTestModeAndOwnerOnly() = runTest {
        val intent = create("NMS1", "u1", 100, "INR").paymentIntentId
        assertFailsWith<DomainException.Forbidden> {
            SimulatePaymentUseCase(payments, provider, settle, PaymentSettings(testMode = false))("u1", intent, true)
        }
        assertFailsWith<DomainException.NotFound> {
            SimulatePaymentUseCase(payments, provider, settle, PaymentSettings(testMode = true))("u2", intent, true)
        }
    }

    @Test
    fun aFailedReportLeavesThePaymentRetryable() = runTest {
        val intent = create("NMS1", "u1", 100, "INR").paymentIntentId
        val flaky = SettlePaymentUseCase(payments) { error("booking-service unavailable") }
        assertFailsWith<IllegalStateException> { flaky(ProviderOutcome(intent, succeeded = true)) }
        assertEquals(PaymentStatus.REQUIRES_PAYMENT, payments.rows.getValue(intent).status)
        settle(ProviderOutcome(intent, succeeded = true))
        assertEquals(PaymentStatus.SUCCEEDED, payments.rows.getValue(intent).status)
    }
}
