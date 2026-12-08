package com.techullurgy.notemyshow.movie.domain

import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.UpsertMovieRequest
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.platform.error.ensure

class ListNowShowingUseCase(private val movies: MovieRepository) {
    /** Most popular first: rating weighted by how many people voted. */
    suspend operator fun invoke(cityId: String): List<MovieSummaryDto> =
        movies.playingIn(cityId).map { it.summary }.sortedByDescending { it.rating * kotlin.math.ln(1.0 + it.votes) }
}

class GetMovieUseCase(private val movies: MovieRepository) {
    suspend operator fun invoke(movieId: String): Movie =
        movies.findById(movieId) ?: throw DomainException.NotFound("Movie $movieId")
}

class UpsertMovieUseCase(private val movies: MovieRepository, private val slugs: (String) -> String) {
    suspend operator fun invoke(movieId: String?, request: UpsertMovieRequest): Movie {
        ensure(request.title.isNotBlank(), "title") { "Title is required" }
        ensure(request.durationMinutes in 1..600, "durationMinutes") { "Duration must be 1-600 minutes" }
        ensure(request.languages.isNotEmpty(), "languages") { "At least one language is required" }
        ensure(request.cityIds.isNotEmpty(), "cityIds") { "Release the movie in at least one city" }
        val existing = movieId?.let { movies.findById(it) ?: throw DomainException.NotFound("Movie $it") }
        val summary = MovieSummaryDto(
            id = existing?.id ?: slugs(request.title),
            title = request.title.trim(),
            posterUrl = request.posterUrl,
            backdropUrl = request.backdropUrl,
            genres = request.genres,
            languages = request.languages,
            formats = request.formats.ifEmpty { listOf("2D") },
            certificate = request.certificate,
            durationMinutes = request.durationMinutes,
            rating = existing?.summary?.rating ?: 0.0,
            votes = existing?.summary?.votes ?: 0,
            releaseDate = request.releaseDate,
        )
        return movies.save(Movie(summary, request.synopsis, request.cast, request.crew, request.trailerUrl, request.cityIds.toSet()))
    }
}
