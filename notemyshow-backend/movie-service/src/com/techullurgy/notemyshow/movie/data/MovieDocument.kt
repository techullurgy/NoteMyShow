package com.techullurgy.notemyshow.movie.data

import com.techullurgy.notemyshow.common.dto.CastMemberDto
import com.techullurgy.notemyshow.common.dto.Certificate
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.movie.domain.Movie
import kotlinx.datetime.LocalDate
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document

@Document("movies")
data class MovieDocument(
    @Id val id: String,
    val title: String,
    val posterUrl: String,
    val backdropUrl: String,
    val genres: List<String>,
    val languages: List<String>,
    val formats: List<String>,
    val certificate: String,
    val durationMinutes: Int,
    val rating: Double,
    val votes: Long,
    val releaseDate: String,
    val synopsis: String,
    val cast: List<PersonDocument>,
    val crew: List<PersonDocument>,
    val trailerUrl: String?,
    @Indexed val cityIds: List<String>,
) {
    data class PersonDocument(val name: String, val role: String, val imageUrl: String?)

    fun toDomain() = Movie(
        summary = MovieSummaryDto(
            id, title, posterUrl, backdropUrl, genres, languages, formats, Certificate.valueOf(certificate),
            durationMinutes, rating, votes, LocalDate.parse(releaseDate),
        ),
        synopsis = synopsis,
        cast = cast.map { CastMemberDto(it.name, it.role, it.imageUrl) },
        crew = crew.map { CastMemberDto(it.name, it.role, it.imageUrl) },
        trailerUrl = trailerUrl,
        cityIds = cityIds.toSet(),
    )

    companion object {
        fun from(movie: Movie) = with(movie.summary) {
            MovieDocument(
                id, title, posterUrl, backdropUrl, genres, languages, formats, certificate.name, durationMinutes,
                rating, votes, releaseDate.toString(), movie.synopsis,
                movie.cast.map { PersonDocument(it.name, it.role, it.imageUrl) },
                movie.crew.map { PersonDocument(it.name, it.role, it.imageUrl) },
                movie.trailerUrl, movie.cityIds.sorted(),
            )
        }
    }
}
