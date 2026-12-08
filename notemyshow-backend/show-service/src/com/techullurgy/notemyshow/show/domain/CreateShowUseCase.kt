package com.techullurgy.notemyshow.show.domain

import com.techullurgy.notemyshow.common.dto.CreateShowRequest
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.platform.error.ensure
import kotlin.time.Clock

/** Schedules a performance and gives it its own copy of the screen's seat template. */
class CreateShowUseCase(
    private val shows: ShowRepository,
    private val seatMaps: SeatMapRepository,
    private val theatres: TheatreDirectory,
    private val movies: MovieDirectory,
    private val clock: Clock,
    private val ids: () -> String,
) {
    suspend operator fun invoke(request: CreateShowRequest): Show {
        ensure(request.startsAt > clock.now(), "startsAt") { "Shows can only be scheduled in the future" }
        ensure(request.priceMultiplier in 0.5..5.0, "priceMultiplier") { "Price multiplier must be between 0.5 and 5" }
        val movie = movies.movie(request.movieId)
        ensure(request.language in movie.languages, "language") { "${movie.title} is not available in ${request.language}" }
        val screen = theatres.screen(request.theatreId, request.screenId)

        val show = Show(
            id = ids(),
            movieId = movie.id,
            theatreId = request.theatreId,
            screenId = screen.id,
            screenName = screen.name,
            startsAt = request.startsAt,
            format = request.format,
            language = request.language,
        )
        if (!shows.insertIfAbsent(show)) throw DomainException.Conflict("Show ${show.id} already exists")
        seatMaps.save(SeatMap(show.id, screen.layout.scaledBy(request.priceMultiplier), emptySet()))
        return show
    }
}
