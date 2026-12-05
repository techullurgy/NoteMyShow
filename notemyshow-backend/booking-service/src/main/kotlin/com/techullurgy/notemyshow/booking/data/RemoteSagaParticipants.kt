package com.techullurgy.notemyshow.booking.data

import com.techullurgy.notemyshow.booking.domain.Booking
import com.techullurgy.notemyshow.booking.domain.BookingNotifier
import com.techullurgy.notemyshow.booking.domain.PaymentGateway
import com.techullurgy.notemyshow.booking.domain.SeatHold
import com.techullurgy.notemyshow.booking.domain.SeatInventory
import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.dto.CreatePaymentIntentCommand
import com.techullurgy.notemyshow.common.dto.NotificationCommand
import com.techullurgy.notemyshow.common.dto.NotificationTemplate
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.common.dto.SeatLockCommand
import com.techullurgy.notemyshow.common.dto.SeatLockResult
import com.techullurgy.notemyshow.common.dto.SeatReleaseCommand
import com.techullurgy.notemyshow.platform.client.InternalClient
import org.slf4j.LoggerFactory
import kotlin.time.Duration

class RemoteSeatInventory(private val shows: InternalClient) : SeatInventory {

    override suspend fun hold(showId: String, bookingId: String, seats: List<String>, ttl: Duration): SeatHold {
        val result = shows.post<SeatLockResult>(ApiRoutes.Internal.seatLocks(showId), SeatLockCommand(bookingId, seats, ttl.inWholeSeconds))
        return if (result.locked) SeatHold.Held(result.priceMinor, result.currency) else SeatHold.Rejected(result.unavailableSeats)
    }

    override suspend fun confirm(showId: String, bookingId: String, seats: List<String>) =
        shows.postWithoutResult(ApiRoutes.Internal.seatConfirm(showId), SeatReleaseCommand(bookingId, seats))

    override suspend fun release(showId: String, bookingId: String, seats: List<String>) =
        shows.postWithoutResult(ApiRoutes.Internal.seatRelease(showId), SeatReleaseCommand(bookingId, seats))
}

class RemotePaymentGateway(private val payments: InternalClient) : PaymentGateway {

    override suspend fun createIntent(bookingId: String, userId: String, amountMinor: Long, currency: String): PaymentInitDto =
        payments.post(ApiRoutes.Internal.PAYMENT_INTENTS, CreatePaymentIntentCommand(bookingId, userId, amountMinor, currency))

    override suspend fun cancel(paymentIntentId: String) =
        payments.postWithoutResult(ApiRoutes.Internal.paymentIntentCancel(paymentIntentId), emptyMap<String, String>())

    override suspend fun refund(paymentIntentId: String) =
        payments.postWithoutResult(ApiRoutes.Internal.paymentIntentRefund(paymentIntentId), emptyMap<String, String>())
}

/** Best effort: a notification outage must never undo a booking. */
class RemoteBookingNotifier(private val notifications: InternalClient) : BookingNotifier {

    private val log = LoggerFactory.getLogger(javaClass)

    override suspend fun confirmed(booking: Booking) = send(booking, NotificationTemplate.BOOKING_CONFIRMED)

    override suspend fun failed(booking: Booking) = send(booking, NotificationTemplate.BOOKING_FAILED)

    private suspend fun send(booking: Booking, template: NotificationTemplate) {
        val email = booking.contactEmail ?: return
        val command = NotificationCommand(
            channel = OtpChannel.EMAIL,
            destination = email,
            template = template,
            params = mapOf(
                "bookingId" to booking.id,
                "seats" to SeatLayoutRules.displayLabel(booking.seats),
                "amount" to "%.2f %s".format(booking.price.totalMinor / 100.0, booking.price.currency),
                "reason" to booking.failureReason.orEmpty(),
            ),
            userId = booking.userId,
        )
        runCatching { notifications.postWithoutResult(ApiRoutes.Internal.NOTIFICATIONS, command) }
            .onFailure { log.warn("Could not notify about booking {}: {}", booking.id, it.message) }
    }
}
