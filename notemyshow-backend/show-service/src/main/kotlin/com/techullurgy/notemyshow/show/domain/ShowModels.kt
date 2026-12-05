package com.techullurgy.notemyshow.show.domain

import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import kotlin.time.Duration
import kotlin.time.Instant

data class Show(
    val id: String,
    val movieId: String,
    val theatreId: String,
    val screenId: String,
    val screenName: String,
    val startsAt: Instant,
    val format: String,
    val language: String,
    val currency: String = "INR",
)

/**
 * A performance's own copy of the screen template (prices already scaled for the show) plus the
 * seats sold so far. Seats held by an in-progress checkout live in [SeatLockStore], not here.
 */
data class SeatMap(
    val showId: String,
    val template: SeatLayoutResponse,
    val bookedSeats: Set<String>,
)

/** Light view of a [SeatMap] used for listings: no seat grid needed. */
data class SeatCounts(val totalSeats: Int, val bookedSeats: Int, val minPriceMinor: Long)

interface ShowRepository {
    suspend fun insertIfAbsent(show: Show): Boolean
    suspend fun findById(id: String): Show?
    suspend fun forMovie(movieId: String, theatreIds: Collection<String>, from: Instant, until: Instant): List<Show>
    suspend fun forTheatre(theatreId: String, from: Instant, until: Instant): List<Show>
}

interface SeatMapRepository {
    suspend fun save(seatMap: SeatMap)
    suspend fun find(showId: String): SeatMap?
    suspend fun counts(showIds: Collection<String>): Map<String, SeatCounts>

    /** Atomically adds [seats] to the sold set. */
    suspend fun markBooked(showId: String, seats: Collection<String>)
}

/**
 * Short-lived per-seat holds, owned by a booking. Implementations must only ever let the owning
 * booking release a hold and must expire holds on their own after the TTL.
 */
interface SeatLockStore {
    /** Holds every seat or none; returns the seats somebody else holds. */
    suspend fun lockAll(showId: String, seats: Collection<String>, bookingId: String, ttl: Duration): List<String>
    suspend fun release(showId: String, seats: Collection<String>, bookingId: String)
    suspend fun holders(showId: String): Map<String, String>
}

interface TheatreDirectory {
    suspend fun theatresIn(cityId: String): List<TheatreSummaryDto>
    suspend fun theatre(theatreId: String): TheatreSummaryDto
    suspend fun screen(theatreId: String, screenId: String): ScreenTemplate
}

data class ScreenTemplate(val id: String, val name: String, val layout: SeatLayoutResponse)

fun interface MovieDirectory {
    suspend fun movie(movieId: String): MovieSummaryDto
}
