package com.techullurgy.notemyshow.booking.api

import com.techullurgy.notemyshow.booking.domain.Booking
import com.techullurgy.notemyshow.booking.domain.CancelBookingUseCase
import com.techullurgy.notemyshow.booking.domain.CreateBookingUseCase
import com.techullurgy.notemyshow.booking.domain.GetBookingUseCase
import com.techullurgy.notemyshow.booking.domain.HandlePaymentOutcomeUseCase
import com.techullurgy.notemyshow.booking.domain.ListBookingsUseCase
import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.CreateBookingRequest
import com.techullurgy.notemyshow.common.dto.PaymentOutcomeEvent
import com.techullurgy.notemyshow.platform.aop.Audited
import com.techullurgy.notemyshow.platform.security.userId
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class BookingController(
    private val createBooking: CreateBookingUseCase,
    private val getBooking: GetBookingUseCase,
    private val listBookings: ListBookingsUseCase,
    private val cancelBooking: CancelBookingUseCase,
) {
    @Audited("booking.create")
    @PostMapping(ApiRoutes.Bookings.ROOT)
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun create(@AuthenticationPrincipal jwt: Jwt, @RequestBody body: CreateBookingRequest): BookingDto =
        createBooking(jwt.userId, jwt.getClaimAsString("email"), body.showId, body.seats).toDto()

    @GetMapping(ApiRoutes.Bookings.ROOT)
    suspend fun mine(@AuthenticationPrincipal jwt: Jwt): List<BookingDto> = listBookings(jwt.userId).map { it.toDto() }

    @GetMapping(ApiRoutes.Bookings.BY_ID)
    suspend fun byId(@AuthenticationPrincipal jwt: Jwt, @PathVariable bookingId: String): BookingDto =
        getBooking(jwt.userId, bookingId).toDto()

    @Audited("booking.cancel")
    @PostMapping(ApiRoutes.Bookings.CANCEL)
    suspend fun cancel(@AuthenticationPrincipal jwt: Jwt, @PathVariable bookingId: String): BookingDto =
        cancelBooking(jwt.userId, bookingId).toDto()
}

/** payment-service reports how a payment ended. */
@RestController
class InternalBookingController(private val handleOutcome: HandlePaymentOutcomeUseCase) {

    @Audited("booking.payment-outcome")
    @PostMapping(ApiRoutes.Internal.PAYMENT_OUTCOME)
    suspend fun outcome(@RequestBody event: PaymentOutcomeEvent): ResponseEntity<Unit> {
        handleOutcome(event.bookingId, event.paymentIntentId, event.succeeded, event.failureReason)
        return ResponseEntity.noContent().build()
    }
}

/** The client secret only matters while the booking can still be paid. */
fun Booking.toDto() = BookingDto(
    id, userId, showId, seats, price, status, createdAt, holdExpiresAt, payment?.takeIf { isPending }, failureReason,
)
