package com.techullurgy.notemyshow.movie.domain

import com.techullurgy.notemyshow.common.dto.CastMemberDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto

/** A title plus where it is playing. Summary fields reuse the shared contract type. */
data class Movie(
    val summary: MovieSummaryDto,
    val synopsis: String,
    val cast: List<CastMemberDto>,
    val crew: List<CastMemberDto>,
    val trailerUrl: String?,
    val cityIds: Set<String>,
) {
    val id: String get() = summary.id
}

interface MovieRepository {
    suspend fun playingIn(cityId: String): List<Movie>
    suspend fun findById(id: String): Movie?
    suspend fun save(movie: Movie): Movie
    suspend fun count(): Long
}
