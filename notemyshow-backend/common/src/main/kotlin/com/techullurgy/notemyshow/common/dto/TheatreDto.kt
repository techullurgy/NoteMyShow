package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateTheatreRequest(val name: String, val city: String, val address: String, val totalScreens: Int)

@Serializable
data class TheatreDto(val id: String, val name: String, val city: String, val address: String, val totalScreens: Int)

@Serializable
data class SeatLayoutItem(
    val seatNumber: String = "",
    val rowName: String = "",
    val columnNumber: Int = 0,
    val gridRow: Int = 0,
    val gridColumn: Int = 0,
    val isAisleSpace: Boolean = false,
    val category: String = "REGULAR",
    val priceMultiplier: Double = 1.0
)

@Serializable
data class CreateScreenRequest(
    val theatreId: String,
    val name: String,
    val totalRows: Int,
    val totalColumns: Int,
    val seats: List<SeatLayoutItem> = emptyList()
)

@Serializable
data class ScreenDto(
    val id: String,
    val theatreId: String,
    val name: String,
    val totalRows: Int,
    val totalColumns: Int,
    val totalSeats: Int,
    val seats: List<SeatLayoutItem>
)

@Serializable
data class ScreenSeatGrid(
    val screenId: String,
    val totalRows: Int,
    val totalColumns: Int,
    val totalSeats: Int,
    val seats: List<SeatLayoutItem>
)
