package com.techullurgy.notemyshow.theatre.domain

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse

/** [TheatreSummaryDto] minus the caller-relative distance. */
data class Theatre(
    val id: String,
    val name: String,
    val brand: String,
    val cityId: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val amenities: List<String>,
    val cancellationAvailable: Boolean,
)

/** An auditorium and its seat template; every show copies [layout] for its own seat states. */
data class Screen(
    val id: String,
    val theatreId: String,
    val name: String,
    val format: String,
    val layout: SeatLayoutResponse,
) {
    val totalSeats: Int get() = layout.layout.count { it is SeatLayoutCell.Seat }
}

data class GeoPoint(val latitude: Double, val longitude: Double)

interface TheatreRepository {
    suspend fun inCity(cityId: String): List<Theatre>
    suspend fun findById(id: String): Theatre?
    suspend fun insert(theatre: Theatre): Theatre
    suspend fun count(): Long
}

interface ScreenRepository {
    suspend fun forTheatre(theatreId: String): List<Screen>
    suspend fun findById(id: String): Screen?
    suspend fun save(screen: Screen): Screen
}

/** Where a city's centre is, used as the default origin for distances. */
fun interface CityLocator {
    suspend fun centreOf(cityId: String): GeoPoint?
}
