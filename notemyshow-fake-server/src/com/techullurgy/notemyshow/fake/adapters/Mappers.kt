package com.techullurgy.notemyshow.fake.adapters

import com.techullurgy.notemyshow.booking.domain.Booking
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.common.dto.PaymentStatusDto
import com.techullurgy.notemyshow.common.dto.ScreenSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.movie.domain.Movie
import com.techullurgy.notemyshow.payment.domain.Payment
import com.techullurgy.notemyshow.theatre.domain.Screen
import com.techullurgy.notemyshow.theatre.domain.Theatre
import com.techullurgy.notemyshow.theatre.domain.toSummary
import com.techullurgy.notemyshow.user.domain.UserProfile

// The real services' api-layer mappers, one for one.

/** user-service UserMappers. */
fun UserProfile.toDto() = UserProfileDto(id, name, email, phone, emailVerified, phoneVerified, preferredCityId)

/** movie-service MovieController. */
fun Movie.toDetails() = MovieDetailsDto(summary, synopsis, cast, crew, trailerUrl)

/** theatre-service TheatreController. */
fun Screen.toSummary() = ScreenSummaryDto(id, theatreId, name, format, totalSeats)

fun Pair<Theatre, List<Screen>>.toDetails() = TheatreDetailsDto(first.toSummary(), second.map { it.toSummary() })

/** booking-service: the client secret only matters while the booking can still be paid. */
fun Booking.toDto() = BookingDto(
    id, userId, showId, seats, price, status, createdAt, holdExpiresAt, payment?.takeIf { isPending }, failureReason,
)

/** payment-service PaymentController. */
fun Payment.toStatusDto() = PaymentStatusDto(bookingId, paymentIntentId, status, failureReason)
