package com.techullurgy.notemyshow.fake.adapters

import com.techullurgy.notemyshow.auth.domain.OtpSender
import com.techullurgy.notemyshow.auth.domain.ProfileDirectory
import com.techullurgy.notemyshow.booking.domain.Booking
import com.techullurgy.notemyshow.booking.domain.BookingNotifier
import com.techullurgy.notemyshow.booking.domain.HandlePaymentOutcomeUseCase
import com.techullurgy.notemyshow.booking.domain.PaymentGateway
import com.techullurgy.notemyshow.booking.domain.SeatHold
import com.techullurgy.notemyshow.booking.domain.SeatInventory
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.NotificationCommand
import com.techullurgy.notemyshow.common.dto.NotificationTemplate
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.common.dto.PaymentStatus
import com.techullurgy.notemyshow.common.dto.SeatLockResult
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.movie.domain.GetMovieUseCase
import com.techullurgy.notemyshow.notification.domain.SendNotificationUseCase
import com.techullurgy.notemyshow.payment.domain.CancelPaymentUseCase
import com.techullurgy.notemyshow.payment.domain.CreatePaymentIntentUseCase
import com.techullurgy.notemyshow.payment.domain.Payment
import com.techullurgy.notemyshow.payment.domain.PaymentOutcomeSink
import com.techullurgy.notemyshow.payment.domain.RefundPaymentUseCase
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.show.domain.ConfirmSeatsUseCase
import com.techullurgy.notemyshow.show.domain.LockSeatsUseCase
import com.techullurgy.notemyshow.show.domain.MovieDirectory
import com.techullurgy.notemyshow.show.domain.ReleaseSeatsUseCase
import com.techullurgy.notemyshow.show.domain.ScreenTemplate
import com.techullurgy.notemyshow.show.domain.TheatreDirectory
import com.techullurgy.notemyshow.theatre.domain.GetScreenUseCase
import com.techullurgy.notemyshow.theatre.domain.GetTheatreUseCase
import com.techullurgy.notemyshow.theatre.domain.ListTheatresUseCase
import com.techullurgy.notemyshow.user.domain.CreateProfileUseCase
import com.techullurgy.notemyshow.user.domain.GetProfileUseCase
import com.techullurgy.notemyshow.user.domain.MarkVerifiedUseCase
import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

// The real services' data/Remote*.kt adapters, with each HTTP call replaced by an in-process [crossService] call.

/** auth → user-service. */
class ProfileDirectoryLink(
    private val create: CreateProfileUseCase,
    private val get: GetProfileUseCase,
    private val markVerified: MarkVerifiedUseCase,
) : ProfileDirectory {
    override suspend fun create(name: String, email: String, phone: String): UserProfileDto = crossService { wire(create.invoke(name, email, phone).toDto()) }
    override suspend fun get(userId: String): UserProfileDto = crossService { wire(get.invoke(userId).toDto()) }
    override suspend fun markVerified(userId: String, channel: OtpChannel): UserProfileDto =
        crossService { wire(markVerified.invoke(userId, channel).toDto()) }
}

/** auth → notification-service. */
class OtpSenderLink(private val send: SendNotificationUseCase, private val ttlMinutes: Long) : OtpSender {
    override suspend fun send(channel: OtpChannel, destination: String, code: String, userId: String) {
        crossService {
            send(NotificationCommand(channel, destination, NotificationTemplate.OTP_CODE, mapOf("code" to code, "minutes" to "$ttlMinutes"), userId))
        }
    }
}

/** show → theatre-service. */
class TheatreDirectoryLink(
    private val list: ListTheatresUseCase,
    private val details: GetTheatreUseCase,
    private val screen: GetScreenUseCase,
) : TheatreDirectory {
    override suspend fun theatresIn(cityId: String): List<TheatreSummaryDto> = crossService { wire(list(cityId, null)) }

    override suspend fun theatre(theatreId: String): TheatreSummaryDto = theatreDetails(theatreId).theatre

    override suspend fun screen(theatreId: String, screenId: String): ScreenTemplate {
        val details = theatreDetails(theatreId)
        val screen = details.screens.firstOrNull { it.id == screenId }
            ?: throw DomainException.NotFound("Screen $screenId in theatre $theatreId")
        return ScreenTemplate(screen.id, screen.name, crossService { wire<SeatLayoutResponse>(this.screen(screenId).layout) })
    }

    private suspend fun theatreDetails(theatreId: String): TheatreDetailsDto = crossService { wire(details(theatreId).toDetails()) }
}

/** show → movie-service. */
class MovieDirectoryLink(private val get: GetMovieUseCase) : MovieDirectory {
    override suspend fun movie(movieId: String): MovieSummaryDto = crossService { wire(get(movieId).toDetails()) }.summary
}

/** Copy of show-service's CachingMovieDirectory: listings reuse movie metadata for [ttl]. */
class CachingMovieDirectory(private val delegate: MovieDirectory, private val ttl: Duration, private val clock: Clock) : MovieDirectory {
    private val cache = ConcurrentHashMap<String, Pair<Instant, MovieSummaryDto>>()

    override suspend fun movie(movieId: String): MovieSummaryDto {
        val now = clock.now()
        cache[movieId]?.let { (storedAt, movie) -> if (now - storedAt < ttl) return movie }
        return delegate.movie(movieId).also { cache[movieId] = now to it }
    }
}

/** booking → show-service (the SAGA's seat steps). */
class SeatInventoryLink(
    private val lock: LockSeatsUseCase,
    private val confirm: ConfirmSeatsUseCase,
    private val release: ReleaseSeatsUseCase,
) : SeatInventory {
    override suspend fun hold(showId: String, bookingId: String, seats: List<String>, ttl: Duration): SeatHold {
        val result = crossService { wire<SeatLockResult>(lock(showId, bookingId, seats, ttl.inWholeSeconds)) }
        return if (result.locked) SeatHold.Held(result.priceMinor, result.currency) else SeatHold.Rejected(result.unavailableSeats)
    }

    override suspend fun confirm(showId: String, bookingId: String, seats: List<String>) = crossService { confirm.invoke(showId, bookingId, seats) }
    override suspend fun release(showId: String, bookingId: String, seats: List<String>) = crossService { release.invoke(showId, bookingId, seats) }
}

/** booking → payment-service. */
class PaymentGatewayLink(
    private val create: CreatePaymentIntentUseCase,
    private val cancel: CancelPaymentUseCase,
    private val refund: RefundPaymentUseCase,
) : PaymentGateway {
    override suspend fun createIntent(bookingId: String, userId: String, amountMinor: Long, currency: String): PaymentInitDto =
        crossService { wire(create(bookingId, userId, amountMinor, currency)) }
    override suspend fun cancel(paymentIntentId: String) = crossService { cancel.invoke(paymentIntentId) }
    override suspend fun refund(paymentIntentId: String) = crossService { refund.invoke(paymentIntentId) }
}

/** booking → notification-service. Best effort: a notification failure must never undo a booking. */
class BookingNotifierLink(private val send: SendNotificationUseCase) : BookingNotifier {
    private val log = LoggerFactory.getLogger("RemoteBookingNotifier")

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
        runCatching { crossService { send.invoke(command) } }
            .onFailure { log.warn("Could not notify about booking {}: {}", booking.id, it.message) }
    }
}

/** payment → booking-service (the SAGA's reply channel). */
class PaymentOutcomeLink(private val handle: () -> HandlePaymentOutcomeUseCase) : PaymentOutcomeSink {
    override suspend fun report(payment: Payment) = crossService {
        handle()(payment.bookingId, payment.paymentIntentId, payment.status == PaymentStatus.SUCCEEDED, payment.failureReason)
    }
}
