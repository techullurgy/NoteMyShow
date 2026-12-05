package com.techullurgy.notemyshow.common.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
enum class Certificate { U, UA, A, S }

@Serializable
data class MovieSummaryDto(
    val id: String,
    val title: String,
    val posterUrl: String,
    val backdropUrl: String,
    val genres: List<String>,
    val languages: List<String>,
    val formats: List<String>,
    val certificate: Certificate,
    val durationMinutes: Int,
    val rating: Double,
    val votes: Long,
    val releaseDate: LocalDate
)

@Serializable
data class CastMemberDto(
    val name: String,
    val role: String,
    val imageUrl: String? = null
)

@Serializable
data class MovieDetailsDto(
    val summary: MovieSummaryDto,
    val synopsis: String,
    val cast: List<CastMemberDto>,
    val crew: List<CastMemberDto>,
    val trailerUrl: String? = null
)

@Serializable
data class UpsertMovieRequest(
    val title: String,
    val synopsis: String,
    val posterUrl: String,
    val backdropUrl: String,
    val genres: List<String>,
    val languages: List<String>,
    val formats: List<String>,
    val certificate: Certificate,
    val durationMinutes: Int,
    val releaseDate: LocalDate,
    val cityIds: List<String>,
    val cast: List<CastMemberDto> = emptyList(),
    val crew: List<CastMemberDto> = emptyList(),
    val trailerUrl: String? = null
)
