package com.techullurgy.notemyshow.feature.catalog.data

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.ShowAvailability
import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.getOrNull
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoCityRepository
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoMovieRepository
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoSchedule
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoSeatLedger
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoShowRepository
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoTheatreRepository
import com.techullurgy.notemyshow.testutil.TestData
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DemoCatalogRepositoriesTest {
    private val date = LocalDate(2026, 12, 5)
    private val ledger = DemoSeatLedger()
    private val shows = DemoShowRepository(ledger)

    @Test
    fun citiesAndMoviesComeFromTheSampleCatalog() = runTest {
        assertEquals(AppResult.Success(SampleCatalog.cities), DemoCityRepository().cities())
        assertEquals(AppResult.Success(SampleCatalog.movies), DemoMovieRepository().nowShowing("kochi"))
    }

    @Test
    fun movieDetailsOrNotFound() = runTest {
        assertEquals(TestData.movie, DemoMovieRepository().details(TestData.movie.id).getOrNull()?.summary)
        assertEquals(AppResult.Failure(AppError.NotFound), DemoMovieRepository().details("missing"))
    }

    @Test
    fun theatresAreScopedToTheCity() = runTest {
        val repo = DemoTheatreRepository()
        val kochi = repo.theatres("kochi").getOrNull()!!
        assertTrue(kochi.isNotEmpty() && kochi.all { it.cityId == "kochi" })
        assertEquals(AppResult.Success(emptyList()), repo.theatres("atlantis"))
    }

    @Test
    fun theatreDetailsListThreeScreensOrNotFound() = runTest {
        val repo = DemoTheatreRepository()
        val details = repo.details(TestData.theatre.id).getOrNull()!!
        assertEquals(TestData.theatre, details.theatre)
        assertEquals(3, details.screens.size)
        assertEquals(AppResult.Failure(AppError.NotFound), repo.details("missing"))
    }

    @Test
    fun showsForAMovieOnlyListCityTheatresPlayingIt() = runTest {
        val movieId = DemoSchedule.showsFor(TestData.theatre.id, date).first().movieId
        val rows = shows.showsForMovie(movieId, TestData.theatre.cityId, date).getOrNull()!!

        assertTrue(rows.isNotEmpty())
        rows.forEach { row ->
            assertEquals(TestData.theatre.cityId, row.theatre.cityId)
            assertTrue(row.shows.isNotEmpty() && row.shows.all { it.movieId == movieId && it.theatreId == row.theatre.id })
        }
        assertEquals(AppResult.Success(emptyList()), shows.showsForMovie("unknown", TestData.theatre.cityId, date))
    }

    @Test
    fun showsForATheatreAreGroupedByMovie() = runTest {
        val rows = shows.showsForTheatre(TestData.theatre.id, date).getOrNull()!!
        assertEquals(rows.map { it.movie.id }.distinct(), rows.map { it.movie.id })
        rows.forEach { row -> assertTrue(row.shows.all { it.movieId == row.movie.id }) }
        assertEquals(12, rows.sumOf { it.shows.size })
    }

    @Test
    fun seatLayoutForUnknownShowsIsNotFound() = runTest {
        assertEquals(AppResult.Failure(AppError.NotFound), shows.seatLayout("garbage"))
        assertEquals(AppResult.Failure(AppError.NotFound), shows.seatLayout("${TestData.theatre.id}~7~x~2026-12-05~0"))
    }

    @Test
    fun seatLayoutIsCappedAndDeterministic() = runTest {
        val showId = DemoSchedule.showsFor(TestData.theatre.id, date).first().id
        val layout = shows.seatLayout(showId).getOrNull()!!

        assertEquals(showId, layout.show.id)
        assertEquals(SeatLayoutRules.MAX_SEATS_PER_BOOKING, layout.maxSelectableSeats)
        assertEquals(layout, shows.seatLayout(showId).getOrNull())
    }

    @Test
    fun seatsBookedInTheDemoAreShownAsBooked() = runTest {
        val showId = DemoSchedule.showsFor(TestData.theatre.id, date).first().id
        val free = SeatLayoutRules.seats(shows.seatLayout(showId).getOrNull()!!.layout.layout)
            .filter { it.state == SeatState.Available }.take(2).map { it.name }

        ledger.book(showId, free)
        ledger.book(showId, free)

        val after = shows.seatLayout(showId).getOrNull()!!.layout.layout.filterIsInstance<SeatLayoutCell.Seat>()
        assertTrue(after.filter { it.name in free }.all { it.state == SeatState.Booked })
        assertEquals(free.toSet(), ledger.booked(showId))
        assertEquals(emptySet(), ledger.booked("other-show"))
    }

    @Test
    fun soldOutShowsHaveNoFreeSeats() = runTest {
        val soldOut = TestData.theatres.asSequence()
            .flatMap { DemoSchedule.showsFor(it.id, date) }
            .first { it.availability == ShowAvailability.SOLD_OUT }
        val seats = SeatLayoutRules.seats(shows.seatLayout(soldOut.id).getOrNull()!!.layout.layout)
        assertTrue(seats.none { it.state == SeatState.Available })
    }
}
