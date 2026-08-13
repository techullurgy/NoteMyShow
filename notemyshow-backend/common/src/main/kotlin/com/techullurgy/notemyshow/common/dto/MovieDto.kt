package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateMovieRequest(
    val title: String,
    val genre: String,
    val language: String,
    val durationMinutes: Int,
    val rating: Double
)

@Serializable
data class MovieDto(
    val id: String,
    val title: String,
    val genre: String,
    val language: String,
    val durationMinutes: Int,
    val rating: Double
)
