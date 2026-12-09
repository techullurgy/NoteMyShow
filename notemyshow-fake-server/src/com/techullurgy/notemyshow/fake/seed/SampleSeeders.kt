package com.techullurgy.notemyshow.fake.seed

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.common.sample.SampleSeatLayouts
import com.techullurgy.notemyshow.movie.domain.Movie
import com.techullurgy.notemyshow.movie.domain.MovieRepository
import com.techullurgy.notemyshow.show.domain.SeatMap
import com.techullurgy.notemyshow.show.domain.SeatMapRepository
import com.techullurgy.notemyshow.show.domain.Show
import com.techullurgy.notemyshow.show.domain.ShowCalendar
import com.techullurgy.notemyshow.show.domain.ShowRepository
import com.techullurgy.notemyshow.theatre.domain.Screen
import com.techullurgy.notemyshow.theatre.domain.ScreenRepository
import com.techullurgy.notemyshow.theatre.domain.SeatLayoutValidator
import com.techullurgy.notemyshow.theatre.domain.Theatre
import com.techullurgy.notemyshow.theatre.domain.TheatreRepository
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.todayIn
import org.slf4j.LoggerFactory
import kotlin.math.abs
import kotlin.time.Clock

// Copies of the real seeders (movie-, theatre- and show-service data layers): same ids, same data.

class SampleMovieSeeder(private val movies: MovieRepository) {
    suspend fun seedIfEmpty() {
        if (movies.count() > 0) return
        val cityIds = SampleCatalog.cities.map { it.id }.toSet()
        SampleCatalog.movies.forEach { summary ->
            val details = SampleCatalog.movieDetails(summary.id) ?: return@forEach
            movies.save(Movie(summary, details.synopsis, details.cast, details.crew, details.trailerUrl, cityIds))
        }
        log.info("Seeded {} sample movies", SampleCatalog.movies.size)
    }
}

class SampleTheatreSeeder(private val theatres: TheatreRepository, private val screens: ScreenRepository) {
    suspend fun seedIfEmpty() {
        if (theatres.count() > 0) return
        SampleCatalog.theatres.forEach { t ->
            theatres.insert(Theatre(t.id, t.name, t.brand, t.cityId, t.address, t.latitude, t.longitude, t.amenities, t.cancellationAvailable))
            SampleCatalog.screens(t.id).forEachIndexed { index, summary ->
                val template = SampleSeatLayouts.forScreen(index)
                val layout = SeatLayoutResponse(template.rows, template.cols, template.cells, template.sections)
                SeatLayoutValidator.validate(layout)
                screens.save(Screen(summary.id, t.id, summary.name, summary.format, layout))
            }
        }
        log.info("Seeded {} sample theatres", SampleCatalog.theatres.size)
    }
}

/** A rolling week of sample shows; ids follow the clients' demo format, so re-running is idempotent. */
class SampleScheduleSeeder(
    private val shows: ShowRepository,
    private val seatMaps: SeatMapRepository,
    private val calendar: ShowCalendar,
    private val clock: Clock,
    private val days: Int = 7,
) {
    private val slots = listOf(LocalTime(10, 15), LocalTime(13, 30), LocalTime(16, 45), LocalTime(19, 30), LocalTime(22, 40))
    private val occupancy = listOf(0.15f, 0.4f, 0.55f, 0.85f)

    suspend fun seed() {
        val today = clock.todayIn(calendar.zone)
        var created = 0
        for (offset in 0 until days) {
            val date = today.plus(DatePeriod(days = offset))
            for (theatre in SampleCatalog.theatres) {
                SampleCatalog.screens(theatre.id).forEachIndexed { screenIndex, screen ->
                    val movie = SampleCatalog.movies[abs(theatre.id.hashCode() + screenIndex * 3 + date.day) % SampleCatalog.movies.size]
                    slots.indices.filter { slot -> (slot + screenIndex) % 4 != 3 }.forEach { slot ->
                        val id = listOf(theatre.id, screenIndex, movie.id, date, slot).joinToString("~")
                        val show = Show(
                            id, movie.id, theatre.id, screen.id, screen.name,
                            date.atTime(slots[slot]).toInstant(calendar.zone), screen.format, movie.languages.first(),
                        )
                        if (shows.insertIfAbsent(show)) {
                            seatMaps.save(seatMapFor(id, screenIndex))
                            created++
                        }
                    }
                }
            }
        }
        if (created > 0) log.info("Scheduled {} sample shows", created)
    }

    private fun seatMapFor(showId: String, screenIndex: Int): SeatMap {
        val template = SampleSeatLayouts.forScreen(screenIndex)
        val ratio = occupancy[abs(showId.hashCode()) % occupancy.size]
        val busy = SampleSeatLayouts.occupancy(template.cells, showId.hashCode(), ratio)
        val booked = busy.filterIsInstance<SeatLayoutCell.Seat>().filter { it.state == SeatState.Booked }.map { it.name }.toSet()
        val cells = busy.map { if (it is SeatLayoutCell.Seat && it.state == SeatState.Booked) it.copy(state = SeatState.Available) else it }
        return SeatMap(showId, SeatLayoutResponse(template.rows, template.cols, cells, template.sections), booked)
    }
}

private val log = LoggerFactory.getLogger("SampleSeeders")
