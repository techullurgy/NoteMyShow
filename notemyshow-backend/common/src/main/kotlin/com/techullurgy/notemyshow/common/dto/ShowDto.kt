package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateShowRequest(
    val movieId: String,
    val theatreId: String,
    val screenId: String,
    val startTime: String,
    val ticketPrice: Double
)

@Serializable
data class ShowDto(
    val id: String,
    val movieId: String,
    val theatreId: String,
    val screenId: String,
    val startTime: String,
    val ticketPrice: Double
)

@Serializable
data class ShowSeatItemDto(
    val seatNumber: String = "",
    val rowName: String = "",
    val columnNumber: Int = 0,
    val gridRow: Int = 0,
    val gridColumn: Int = 0,
    val isAisleSpace: Boolean = false,
    val category: String = "REGULAR",
    val price: Double = 0.0,
    val status: String = "AVAILABLE",
    val lockedByBookingId: String? = null
)

@Serializable
data class ShowSeatLayoutDto(
    val showId: String,
    val movieId: String,
    val theatreId: String,
    val screenId: String,
    val seats: List<ShowSeatItemDto>
)

