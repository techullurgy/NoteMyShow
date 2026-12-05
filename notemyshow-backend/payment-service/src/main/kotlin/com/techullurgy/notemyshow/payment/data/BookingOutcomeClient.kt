package com.techullurgy.notemyshow.payment.data

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.PaymentOutcomeEvent
import com.techullurgy.notemyshow.common.dto.PaymentStatus
import com.techullurgy.notemyshow.payment.domain.Payment
import com.techullurgy.notemyshow.payment.domain.PaymentOutcomeSink
import com.techullurgy.notemyshow.platform.client.InternalClient

class BookingOutcomeClient(private val bookings: InternalClient) : PaymentOutcomeSink {
    override suspend fun report(payment: Payment) = bookings.postWithoutResult(
        ApiRoutes.Internal.PAYMENT_OUTCOME,
        PaymentOutcomeEvent(payment.bookingId, payment.paymentIntentId, payment.status == PaymentStatus.SUCCEEDED, payment.failureReason),
    )
}
