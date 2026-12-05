package com.techullurgy.notemyshow.show.data

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.platform.client.InternalClient
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.show.domain.MovieDirectory
import com.techullurgy.notemyshow.show.domain.ScreenTemplate
import com.techullurgy.notemyshow.show.domain.TheatreDirectory
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

class RemoteTheatreDirectory(private val client: InternalClient) : TheatreDirectory {

    override suspend fun theatresIn(cityId: String): List<TheatreSummaryDto> =
        client.get(ApiRoutes.Theatres.ROOT, "cityId" to cityId)

    override suspend fun theatre(theatreId: String): TheatreSummaryDto =
        client.get<TheatreDetailsDto>(ApiRoutes.Theatres.byId(theatreId)).theatre

    override suspend fun screen(theatreId: String, screenId: String): ScreenTemplate {
        val details = client.get<TheatreDetailsDto>(ApiRoutes.Theatres.byId(theatreId))
        val screen = details.screens.firstOrNull { it.id == screenId }
            ?: throw DomainException.NotFound("Screen $screenId in theatre $theatreId")
        return ScreenTemplate(screen.id, screen.name, client.get<SeatLayoutResponse>(ApiRoutes.Theatres.screenLayout(screenId)))
    }
}

class RemoteMovieDirectory(private val client: InternalClient) : MovieDirectory {
    override suspend fun movie(movieId: String): MovieSummaryDto = client.get<MovieDetailsDto>(ApiRoutes.Movies.byId(movieId)).summary
}

/** Decorator: movie metadata changes rarely, so listings reuse it for a short while. */
class CachingMovieDirectory(
    private val delegate: MovieDirectory,
    private val ttl: Duration,
    private val clock: Clock,
) : MovieDirectory {
    private val cache = ConcurrentHashMap<String, Pair<Instant, MovieSummaryDto>>()

    override suspend fun movie(movieId: String): MovieSummaryDto {
        val now = clock.now()
        cache[movieId]?.let { (storedAt, movie) -> if (now - storedAt < ttl) return movie }
        return delegate.movie(movieId).also { cache[movieId] = now to it }
    }
}
