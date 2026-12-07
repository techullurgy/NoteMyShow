package com.techullurgy.notemyshow.core.designsystem.preview

import com.techullurgy.notemyshow.common.core.BookingPricing
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.common.dto.MovieShowsDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.common.dto.ShowAvailability
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.common.dto.TheatreShowsDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.common.sample.SampleSeatLayouts
import kotlinx.datetime.LocalDate
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** Fixed sample data for previews: the demo catalogue plus a few hand-made shows and bookings. */
object PreviewData {
    val now: Instant = Instant.parse("2026-12-05T08:00:00Z")
    val today: LocalDate = LocalDate(2026, 12, 5)
    val dates: List<LocalDate> = (5..11).map { LocalDate(2026, 12, it) }

    val cities: List<CityDto> = SampleCatalog.cities
    val city: CityDto = cities.first()
    val movies: List<MovieSummaryDto> = SampleCatalog.movies
    val movie: MovieSummaryDto = movies.first()
    val movieDetails: MovieDetailsDto = checkNotNull(SampleCatalog.movieDetails(movie.id))
    val theatres: List<TheatreSummaryDto> = SampleCatalog.theatres.filter { it.cityId == city.id }
    val theatre: TheatreSummaryDto = theatres.first().copy(distanceKm = 2.4)
    val theatreDetails = TheatreDetailsDto(theatre, SampleCatalog.screens(theatre.id))

    private val slots = listOf(
        135 to ShowAvailability.AVAILABLE,
        255 to ShowAvailability.FAST_FILLING,
        420 to ShowAvailability.ALMOST_FULL,
        570 to ShowAvailability.SOLD_OUT,
    )

    fun shows(movie: MovieSummaryDto = this.movie, theatre: TheatreSummaryDto = this.theatre): List<ShowDto> =
        slots.mapIndexed { i, (offset, availability) ->
            ShowDto(
                id = "${theatre.id}-${movie.id}-$i", movieId = movie.id, theatreId = theatre.id,
                screenId = "${theatre.id}-s$i", screenName = "Screen ${i + 1}", startsAt = now + offset.minutes,
                format = if (i == 2) "IMAX 3D" else "2D", language = movie.languages.first(),
                minPriceMinor = 18_000, currency = "INR", availability = availability,
            )
        }

    val show: ShowDto = shows().first()
    val theatreShows: List<TheatreShowsDto> = theatres.take(3).map { TheatreShowsDto(it, shows(theatre = it)) }
    val movieShows: List<MovieShowsDto> = movies.take(3).map { MovieShowsDto(it, shows(movie = it)) }

    val seatLayout: ShowSeatLayoutDto = SampleSeatLayouts.lounge.let { hall ->
        ShowSeatLayoutDto(
            show = show,
            maxSelectableSeats = 10,
            layout = SeatLayoutResponse(hall.rows, hall.cols, SampleSeatLayouts.occupancy(hall.cells, seed = 7, ratio = 0.3f), hall.sections),
        )
    }

    fun booking(status: BookingStatus = BookingStatus.PENDING_PAYMENT, seats: List<String> = listOf("C5", "C6")) = BookingDto(
        id = "NMS7Q2K9",
        userId = "u1",
        showId = show.id,
        seats = seats,
        price = BookingPricing.breakdown(85_000L * seats.size, seats.size),
        status = status,
        createdAt = now,
        holdExpiresAt = now + 8.minutes,
        payment = PaymentInitDto("pi_preview", "secret_preview", "pk_test_preview"),
        failureReason = if (status == BookingStatus.FAILED) "Your bank declined the payment" else null,
    )

    val emailChallenge = OtpChallenge(
        challengeId = "c1", channel = OtpChannel.EMAIL, purpose = OtpPurpose.EMAIL_VERIFICATION,
        maskedDestination = "a***@example.com", codeLength = 6, expiresInSeconds = 300, resendAfterSeconds = 30,
    )
    val smsChallenge = emailChallenge.copy(
        challengeId = "c2", channel = OtpChannel.SMS, purpose = OtpPurpose.PHONE_LOGIN, maskedDestination = "+91 ••••• 43210",
    )

    val user = UserProfileDto("u1", "Asha Raman", "asha@example.com", "+919876543210", emailVerified = true, phoneVerified = false)
}
