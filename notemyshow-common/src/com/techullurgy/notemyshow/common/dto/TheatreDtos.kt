package com.techullurgy.notemyshow.common.dto

import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import kotlinx.serialization.Serializable

@Serializable
data class TheatreSummaryDto(
    val id: String,
    val name: String,
    val brand: String,
    val cityId: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val amenities: List<String> = emptyList(),
    val cancellationAvailable: Boolean = false,
    val distanceKm: Double? = null
)

@Serializable
data class ScreenSummaryDto(
    val id: String,
    val theatreId: String,
    val name: String,
    val format: String,
    val totalSeats: Int
)

@Serializable
data class TheatreDetailsDto(
    val theatre: TheatreSummaryDto,
    val screens: List<ScreenSummaryDto>
)

@Serializable
data class CreateTheatreRequest(
    val name: String,
    val brand: String,
    val cityId: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val amenities: List<String> = emptyList(),
    val cancellationAvailable: Boolean = false
)

/** Screen template: every cell is authored as Available/NotAvailable; shows copy it per performance. */
@Serializable
data class CreateScreenRequest(
    val theatreId: String,
    val name: String,
    val format: String,
    val layout: SeatLayoutResponse
)
