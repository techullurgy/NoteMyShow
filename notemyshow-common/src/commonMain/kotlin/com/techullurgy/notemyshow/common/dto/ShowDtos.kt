package com.techullurgy.notemyshow.common.dto

import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
enum class ShowAvailability { AVAILABLE, FAST_FILLING, ALMOST_FULL, SOLD_OUT }

@Serializable
data class ShowDto(
    val id: String,
    val movieId: String,
    val theatreId: String,
    val screenId: String,
    val screenName: String,
    val startsAt: Instant,
    val format: String,
    val language: String,
    val minPriceMinor: Long,
    val currency: String,
    val availability: ShowAvailability
)

/** One theatre row on the movie "book tickets" page. */
@Serializable
data class TheatreShowsDto(
    val theatre: TheatreSummaryDto,
    val shows: List<ShowDto>
)

/** One movie row on the theatre details page. */
@Serializable
data class MovieShowsDto(
    val movie: MovieSummaryDto,
    val shows: List<ShowDto>
)

@Serializable
data class ShowSeatLayoutDto(
    val show: ShowDto,
    val maxSelectableSeats: Int,
    val layout: SeatLayoutResponse
)

@Serializable
data class CreateShowRequest(
    val movieId: String,
    val theatreId: String,
    val screenId: String,
    val startsAt: Instant,
    val format: String,
    val language: String,
    val priceMultiplier: Double = 1.0
)
