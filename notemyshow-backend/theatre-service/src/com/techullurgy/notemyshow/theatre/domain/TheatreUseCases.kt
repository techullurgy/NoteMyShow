package com.techullurgy.notemyshow.theatre.domain

import com.techullurgy.notemyshow.common.dto.CreateScreenRequest
import com.techullurgy.notemyshow.common.dto.CreateTheatreRequest
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.platform.error.ensure
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

class ListTheatresUseCase(private val theatres: TheatreRepository, private val cities: CityLocator) {
    /** Nearest first, measured from [origin] or else from the city centre. */
    suspend operator fun invoke(cityId: String, origin: GeoPoint? = null): List<TheatreSummaryDto> {
        val from = origin ?: cities.centreOf(cityId)
        return theatres.inCity(cityId)
            .map { it.toSummary(from?.let { point -> distanceKm(point, GeoPoint(it.latitude, it.longitude)) }) }
            .sortedWith(compareBy<TheatreSummaryDto, Double?>(nullsLast()) { it.distanceKm }.thenBy { it.name })
    }
}

class GetTheatreUseCase(private val theatres: TheatreRepository, private val screens: ScreenRepository) {
    suspend operator fun invoke(theatreId: String): Pair<Theatre, List<Screen>> {
        val theatre = theatres.findById(theatreId) ?: throw DomainException.NotFound("Theatre $theatreId")
        return theatre to screens.forTheatre(theatreId).sortedBy { it.name }
    }
}

class GetScreenUseCase(private val screens: ScreenRepository) {
    suspend operator fun invoke(screenId: String): Screen =
        screens.findById(screenId) ?: throw DomainException.NotFound("Screen $screenId")
}

class CreateTheatreUseCase(private val theatres: TheatreRepository, private val ids: () -> String) {
    suspend operator fun invoke(request: CreateTheatreRequest): Theatre {
        ensure(request.name.isNotBlank(), "name") { "Name is required" }
        ensure(request.latitude in -90.0..90.0 && request.longitude in -180.0..180.0, "location") { "Invalid coordinates" }
        return theatres.insert(
            Theatre(
                ids(), request.name.trim(), request.brand.trim(), request.cityId, request.address.trim(),
                request.latitude, request.longitude, request.amenities, request.cancellationAvailable,
            ),
        )
    }
}

class CreateScreenUseCase(
    private val theatres: TheatreRepository,
    private val screens: ScreenRepository,
    private val ids: () -> String,
) {
    suspend operator fun invoke(request: CreateScreenRequest): Screen {
        theatres.findById(request.theatreId) ?: throw DomainException.NotFound("Theatre ${request.theatreId}")
        ensure(request.name.isNotBlank(), "name") { "Screen name is required" }
        SeatLayoutValidator.validate(request.layout)
        return screens.save(Screen(ids(), request.theatreId, request.name.trim(), request.format, request.layout))
    }
}

fun Theatre.toSummary(distanceKm: Double? = null) = TheatreSummaryDto(
    id, name, brand, cityId, address, latitude, longitude, amenities, cancellationAvailable, distanceKm,
)

/** Great-circle distance, rounded to 100 m. */
internal fun distanceKm(a: GeoPoint, b: GeoPoint): Double {
    fun Double.rad() = this * Math.PI / 180
    val dLat = (b.latitude - a.latitude).rad()
    val dLon = (b.longitude - a.longitude).rad()
    val h = sin(dLat / 2).pow(2) + cos(a.latitude.rad()) * cos(b.latitude.rad()) * sin(dLon / 2).pow(2)
    return (2 * 6371.0 * asin(sqrt(h)) * 10).roundToInt() / 10.0
}
