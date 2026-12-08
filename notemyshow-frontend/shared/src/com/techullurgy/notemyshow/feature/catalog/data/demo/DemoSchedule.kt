package com.techullurgy.notemyshow.feature.catalog.data.demo

import com.techullurgy.notemyshow.common.sample.SampleSeatLayouts
import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.common.dto.ShowAvailability
import com.techullurgy.notemyshow.common.dto.ShowDto
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlin.math.abs

/**
 * Generates a deterministic schedule. Show ids are self-describing
 * (`theatre~screen~movie~date~slot`) so any id can be resolved without a lookup table.
 */
object DemoSchedule {

    private val slots = listOf(LocalTime(10, 15), LocalTime(13, 30), LocalTime(16, 45), LocalTime(19, 30), LocalTime(22, 40))

    data class ShowKey(val theatreId: String, val screen: Int, val movieId: String, val date: LocalDate, val slot: Int) {
        val id: String get() = listOf(theatreId, screen, movieId, date, slot).joinToString("~")
    }

    /** Resolves an id only if the schedule really has that show (known theatre, screen, movie and slot). */
    fun parse(showId: String): ShowKey? {
        val p = showId.split("~").takeIf { it.size == 5 } ?: return null
        val key = runCatching { ShowKey(p[0], p[1].toInt(), p[2], LocalDate.parse(p[3]), p[4].toInt()) }.getOrNull() ?: return null
        if (SampleCatalog.theatres.none { it.id == key.theatreId }) return null
        if (key.screen !in screenIndices || key.slot !in slots.indices) return null
        return key.takeIf { scheduled(key.theatreId, key.date).any { it == key } }
    }

    /** Each screen runs one movie per day, rotating by theatre and date. */
    fun showsFor(theatreId: String, date: LocalDate): List<ShowDto> = scheduled(theatreId, date).map(::toShow)

    private val screenIndices = 0 until 3

    private fun scheduled(theatreId: String, date: LocalDate): List<ShowKey> {
        val movies = SampleCatalog.movies
        return screenIndices.flatMap { screen ->
            val movie = movies[abs(theatreId.hashCode() + screen * 3 + date.day) % movies.size]
            slots.indices
                .filter { slot -> (slot + screen) % 4 != 3 }
                .map { slot -> ShowKey(theatreId, screen, movie.id, date, slot) }
        }
    }

    fun toShow(key: ShowKey): ShowDto {
        val template = SampleSeatLayouts.forScreen(key.screen)
        val screens = SampleCatalog.screens(key.theatreId)
        val hash = abs(key.id.hashCode())
        val format = when (key.screen) { 1 -> "IMAX"; 2 -> "4DX"; else -> "2D" }
        return ShowDto(
            id = key.id,
            movieId = key.movieId,
            theatreId = key.theatreId,
            screenId = screens[key.screen].id,
            screenName = screens[key.screen].name,
            startsAt = key.date.atTime(slots[key.slot]).toInstant(TimeZone.currentSystemDefault()),
            format = format,
            language = SampleCatalog.movies.first { it.id == key.movieId }.languages.first(),
            minPriceMinor = template.sections.minOf { it.priceMinor },
            currency = "INR",
            availability = ShowAvailability.entries[hash % ShowAvailability.entries.size],
        )
    }

    fun occupancyRatio(availability: ShowAvailability): Float = when (availability) {
        ShowAvailability.AVAILABLE -> 0.18f
        ShowAvailability.FAST_FILLING -> 0.45f
        ShowAvailability.ALMOST_FULL -> 0.75f
        ShowAvailability.SOLD_OUT -> 1f
    }
}
