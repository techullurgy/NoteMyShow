package com.techullurgy.notemyshow.show.domain

import com.techullurgy.notemyshow.common.dto.ShowAvailability
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlin.time.Instant

/** Calendar rules: which instants belong to a "show date" in the cinema's time zone. */
class ShowCalendar(val zone: TimeZone) {
    fun dayBounds(date: LocalDate): Pair<Instant, Instant> =
        date.atStartOfDayIn(zone) to date.plus(DatePeriod(days = 1)).atStartOfDayIn(zone)
}

object AvailabilityPolicy {
    fun of(counts: SeatCounts?): ShowAvailability {
        if (counts == null || counts.totalSeats == 0) return ShowAvailability.AVAILABLE
        val sold = counts.bookedSeats.toDouble() / counts.totalSeats
        return when {
            sold >= 1.0 -> ShowAvailability.SOLD_OUT
            sold >= 0.8 -> ShowAvailability.ALMOST_FULL
            sold >= 0.5 -> ShowAvailability.FAST_FILLING
            else -> ShowAvailability.AVAILABLE
        }
    }
}

/** Show prices scale every section of the screen template. */
fun SeatLayoutResponse.scaledBy(multiplier: Double): SeatLayoutResponse =
    if (multiplier == 1.0) this
    else copy(sections = sections.map { it.copy(priceMinor = (it.priceMinor * multiplier).toLong()) })

fun Show.toDto(counts: SeatCounts?) = ShowDto(
    id = id,
    movieId = movieId,
    theatreId = theatreId,
    screenId = screenId,
    screenName = screenName,
    startsAt = startsAt,
    format = format,
    language = language,
    minPriceMinor = counts?.minPriceMinor ?: 0,
    currency = currency,
    availability = AvailabilityPolicy.of(counts),
)
