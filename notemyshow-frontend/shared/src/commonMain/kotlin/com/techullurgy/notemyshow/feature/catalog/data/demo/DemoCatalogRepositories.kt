package com.techullurgy.notemyshow.feature.catalog.data.demo

import com.techullurgy.notemyshow.common.sample.SampleSeatLayouts
import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.common.dto.MovieShowsDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.common.dto.TheatreShowsDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.catalog.domain.CityRepository
import com.techullurgy.notemyshow.feature.catalog.domain.MovieRepository
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.feature.catalog.domain.TheatreRepository
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate

private const val LATENCY_MS = 350L

private suspend fun <T> demo(value: T?): AppResult<T> {
    delay(LATENCY_MS)
    return if (value == null) AppResult.Failure(AppError.NotFound) else AppResult.Success(value)
}

class DemoCityRepository : CityRepository {
    override suspend fun cities(): AppResult<List<CityDto>> = demo(SampleCatalog.cities)
}

class DemoMovieRepository : MovieRepository {
    override suspend fun nowShowing(cityId: String): AppResult<List<MovieSummaryDto>> = demo(SampleCatalog.movies)
    override suspend fun details(movieId: String): AppResult<MovieDetailsDto> = demo(SampleCatalog.movieDetails(movieId))
}

class DemoTheatreRepository : TheatreRepository {
    override suspend fun theatres(cityId: String): AppResult<List<TheatreSummaryDto>> =
        demo(SampleCatalog.theatres.filter { it.cityId == cityId })

    override suspend fun details(theatreId: String): AppResult<TheatreDetailsDto> =
        demo(SampleCatalog.theatres.firstOrNull { it.id == theatreId }?.let { TheatreDetailsDto(it, SampleCatalog.screens(it.id)) })
}

/** Seats booked through the demo booking flow are remembered for the app session. */
class DemoSeatLedger {
    private val booked = mutableMapOf<String, MutableSet<String>>()
    fun booked(showId: String): Set<String> = booked[showId].orEmpty()
    fun book(showId: String, seats: Collection<String>) {
        booked.getOrPut(showId) { mutableSetOf() }.addAll(seats)
    }
}

class DemoShowRepository(private val ledger: DemoSeatLedger) : ShowRepository {

    override suspend fun showsForMovie(movieId: String, cityId: String, date: LocalDate): AppResult<List<TheatreShowsDto>> =
        demo(
            SampleCatalog.theatres.filter { it.cityId == cityId }.mapNotNull { theatre ->
                val shows = DemoSchedule.showsFor(theatre.id, date).filter { it.movieId == movieId }
                shows.takeIf { it.isNotEmpty() }?.let { TheatreShowsDto(theatre, it) }
            }
        )

    override suspend fun showsForTheatre(theatreId: String, date: LocalDate): AppResult<List<MovieShowsDto>> =
        demo(
            DemoSchedule.showsFor(theatreId, date)
                .groupBy { it.movieId }
                .map { (movieId, shows) -> MovieShowsDto(SampleCatalog.movies.first { it.id == movieId }, shows) }
        )

    override suspend fun seatLayout(showId: String): AppResult<ShowSeatLayoutDto> {
        val key = DemoSchedule.parse(showId) ?: return demo(null)
        val show = DemoSchedule.toShow(key)
        val template = SampleSeatLayouts.forScreen(key.screen)
        val occupied = SampleSeatLayouts.occupancy(template.cells, showId.hashCode(), DemoSchedule.occupancyRatio(show.availability))
        val cells = SeatLayoutRules.withState(occupied, ledger.booked(showId), SeatState.Booked)
        return demo(
            ShowSeatLayoutDto(
                show = show,
                maxSelectableSeats = SeatLayoutRules.MAX_SEATS_PER_BOOKING,
                layout = SeatLayoutResponse(template.rows, template.cols, cells, template.sections),
            )
        )
    }
}
