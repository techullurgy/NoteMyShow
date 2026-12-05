package com.techullurgy.notemyshow.movie.data

import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.movie.domain.Movie
import com.techullurgy.notemyshow.movie.domain.MovieRepository
import org.slf4j.LoggerFactory

/** Loads the shared sample catalog into an empty store, playing in every sample city. */
class SampleMovieSeeder(private val movies: MovieRepository) {

    private val log = LoggerFactory.getLogger(javaClass)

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
