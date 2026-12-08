package com.techullurgy.notemyshow.show.domain

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.MovieShowsDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.dto.TheatreShowsDto
import com.techullurgy.notemyshow.platform.error.DomainException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.datetime.LocalDate
import kotlin.time.Clock

class ShowsForMovieUseCase(
    private val shows: ShowRepository,
    private val seatMaps: SeatMapRepository,
    private val theatres: TheatreDirectory,
    private val calendar: ShowCalendar,
    private val clock: Clock,
) {
    suspend operator fun invoke(movieId: String, cityId: String, date: LocalDate): List<TheatreShowsDto> {
        val theatresInCity = theatres.theatresIn(cityId).associateBy { it.id }
        if (theatresInCity.isEmpty()) return emptyList()
        val (from, until) = calendar.dayBounds(date)
        val upcoming = shows.forMovie(movieId, theatresInCity.keys, maxOf(from, clock.now()), until)
        val counts = seatMaps.counts(upcoming.map { it.id })
        return upcoming.groupBy { it.theatreId }
            .map { (theatreId, list) ->
                TheatreShowsDto(theatresInCity.getValue(theatreId), list.sortedBy { it.startsAt }.map { it.toDto(counts[it.id]) })
            }
            .sortedWith(compareBy(nullsLast()) { it.theatre.distanceKm })
    }
}

class ShowsForTheatreUseCase(
    private val shows: ShowRepository,
    private val seatMaps: SeatMapRepository,
    private val movies: MovieDirectory,
    private val calendar: ShowCalendar,
    private val clock: Clock,
) {
    suspend operator fun invoke(theatreId: String, date: LocalDate): List<MovieShowsDto> = coroutineScope {
        val (from, until) = calendar.dayBounds(date)
        val upcoming = shows.forTheatre(theatreId, maxOf(from, clock.now()), until)
        val counts = seatMaps.counts(upcoming.map { it.id })
        upcoming.groupBy { it.movieId }
            .map { (movieId, list) ->
                async { MovieShowsDto(movies.movie(movieId), list.sortedBy { it.startsAt }.map { it.toDto(counts[it.id]) }) }
            }
            .awaitAll()
            .sortedBy { it.shows.first().startsAt }
    }
}

/** The seat grid as a buyer sees it: sold seats and other people's holds both read as Booked. */
class GetSeatLayoutUseCase(
    private val shows: ShowRepository,
    private val loader: SeatMapLoader,
    private val locks: SeatLockStore,
) {
    suspend operator fun invoke(showId: String): ShowSeatLayoutDto {
        val show = shows.findById(showId) ?: throw DomainException.NotFound("Show $showId")
        val seatMap = loader.load(showId)
        val taken = seatMap.bookedSeats + locks.holders(showId).keys
        val cells = seatMap.template.layout.map { cell ->
            if (cell is SeatLayoutCell.Seat && cell.state == SeatState.Available && cell.name in taken) cell.copy(state = SeatState.Booked)
            else cell
        }
        val counts = SeatCounts(
            totalSeats = cells.count { it is SeatLayoutCell.Seat },
            bookedSeats = seatMap.bookedSeats.size,
            minPriceMinor = seatMap.template.sections.minOfOrNull { it.priceMinor } ?: 0,
        )
        return ShowSeatLayoutDto(show.toDto(counts), SeatLayoutRules.MAX_SEATS_PER_BOOKING, seatMap.template.copy(layout = cells))
    }
}

class GetShowUseCase(private val shows: ShowRepository) {
    suspend operator fun invoke(showId: String): Show = shows.findById(showId) ?: throw DomainException.NotFound("Show $showId")
}
