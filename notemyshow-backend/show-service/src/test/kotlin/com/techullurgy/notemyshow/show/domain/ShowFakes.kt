package com.techullurgy.notemyshow.show.domain

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatSection
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

class FixedClock(var now: Instant) : Clock {
    override fun now(): Instant = now
}

class InMemoryShows : ShowRepository {
    val shows = mutableMapOf<String, Show>()
    override suspend fun insertIfAbsent(show: Show) = shows.putIfAbsent(show.id, show) == null
    override suspend fun findById(id: String) = shows[id]
    override suspend fun forMovie(movieId: String, theatreIds: Collection<String>, from: Instant, until: Instant) =
        shows.values.filter { it.movieId == movieId && it.theatreId in theatreIds && it.startsAt >= from && it.startsAt < until }
    override suspend fun forTheatre(theatreId: String, from: Instant, until: Instant) =
        shows.values.filter { it.theatreId == theatreId && it.startsAt >= from && it.startsAt < until }
}

class InMemorySeatMaps : SeatMapRepository {
    val maps = mutableMapOf<String, SeatMap>()
    override suspend fun save(seatMap: SeatMap) { maps[seatMap.showId] = seatMap }
    override suspend fun find(showId: String) = maps[showId]
    override suspend fun counts(showIds: Collection<String>) = showIds.mapNotNull { id ->
        maps[id]?.let { id to SeatCounts(it.template.layout.count { c -> c is SeatLayoutCell.Seat }, it.bookedSeats.size, 100) }
    }.toMap()
    override suspend fun markBooked(showId: String, seats: Collection<String>) {
        maps[showId] = maps.getValue(showId).let { it.copy(bookedSeats = it.bookedSeats + seats) }
    }
}

/** Same contract as the Redis store: all-or-nothing, owner-only release. */
class InMemoryLocks : SeatLockStore {
    val held = mutableMapOf<String, MutableMap<String, String>>()
    override suspend fun lockAll(showId: String, seats: Collection<String>, bookingId: String, ttl: Duration): List<String> {
        val show = held.getOrPut(showId) { mutableMapOf() }
        val taken = seats.filter { show[it] != null && show[it] != bookingId }
        if (taken.isEmpty()) seats.forEach { show[it] = bookingId }
        return taken
    }
    override suspend fun release(showId: String, seats: Collection<String>, bookingId: String) {
        val show = held[showId] ?: return
        seats.forEach { if (show[it] == bookingId) show.remove(it) }
    }
    override suspend fun holders(showId: String): Map<String, String> = held[showId].orEmpty().toMap()
}

/** Row 0: A1 A2 [aisle] A3 NA ; prices 200.00 per seat. */
fun smallLayout() = SeatLayoutResponse(
    rows = 1,
    cols = 5,
    layout = listOf(
        SeatLayoutCell.Seat(0, 0, "A1", 0, SeatState.Available),
        SeatLayoutCell.Seat(0, 1, "A2", 0, SeatState.Available),
        SeatLayoutCell.EmptySpace(0, 2),
        SeatLayoutCell.Seat(0, 3, "A3", 0, SeatState.Available),
        SeatLayoutCell.Seat(0, 4, "A4", 0, SeatState.NotAvailable),
    ),
    sections = listOf(SeatSection("std", "Standard", 20_000, 0, 0)),
)
