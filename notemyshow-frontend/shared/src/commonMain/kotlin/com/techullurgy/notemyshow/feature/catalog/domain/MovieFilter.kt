package com.techullurgy.notemyshow.feature.catalog.domain

import com.techullurgy.notemyshow.common.dto.MovieSummaryDto

/** Pure filter model for the movies listing. Empty sets mean "any". */
data class MovieFilter(
    val languages: Set<String> = emptySet(),
    val genres: Set<String> = emptySet(),
    val query: String = "",
) {
    fun matches(movie: MovieSummaryDto): Boolean =
        (languages.isEmpty() || movie.languages.any { it in languages }) &&
            (genres.isEmpty() || movie.genres.any { it in genres }) &&
            (query.isBlank() || movie.title.contains(query.trim(), ignoreCase = true))

    val isActive: Boolean get() = languages.isNotEmpty() || genres.isNotEmpty() || query.isNotBlank()
}

data class FilterOptions(val languages: List<String>, val genres: List<String>) {
    companion object {
        fun from(movies: List<MovieSummaryDto>) = FilterOptions(
            languages = movies.flatMap { it.languages }.distinct().sorted(),
            genres = movies.flatMap { it.genres }.distinct().sorted(),
        )
    }
}
