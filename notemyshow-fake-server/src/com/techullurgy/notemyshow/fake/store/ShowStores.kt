package com.techullurgy.notemyshow.fake.store

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.show.domain.SeatCounts
import com.techullurgy.notemyshow.show.domain.SeatLockStore
import com.techullurgy.notemyshow.show.domain.SeatMap
import com.techullurgy.notemyshow.show.domain.SeatMapRepository
import com.techullurgy.notemyshow.show.domain.Show
import com.techullurgy.notemyshow.show.domain.ShowRepository
import com.techullurgy.notemyshow.fake.adapters.wire
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/** show-service `shows` table (Postgres): `INSERT … ON CONFLICT (id) DO NOTHING`, times kept to the microsecond. */
class InMemoryShowRepository : ShowRepository {
    private val rows = LinkedHashMap<String, Show>()
    private val mutex = Mutex()
    private val constraints = Constraints("shows")

    override suspend fun insertIfAbsent(show: Show): Boolean = mutex.withLock {
        with(constraints) {
            maxLength("id", show.id, 160)
            maxLength("movie_id", show.movieId, 96)
            maxLength("theatre_id", show.theatreId, 96)
            maxLength("screen_id", show.screenId, 120)
            maxLength("screen_name", show.screenName, 120)
            maxLength("format", show.format, 16)
            maxLength("language", show.language, 40)
            maxLength("currency", show.currency, 3)
        }
        if (show.id in rows) return@withLock false
        rows[show.id] = show.copy(startsAt = show.startsAt.toMicros())
        true
    }

    override suspend fun findById(id: String) = mutex.withLock { rows[id] }

    override suspend fun forMovie(movieId: String, theatreIds: Collection<String>, from: Instant, until: Instant) = mutex.withLock {
        rows.values.filter { it.movieId == movieId && it.theatreId in theatreIds && it.startsAt >= from && it.startsAt < until }
            .sortedBy { it.startsAt }
    }

    override suspend fun forTheatre(theatreId: String, from: Instant, until: Instant) = mutex.withLock {
        rows.values.filter { it.theatreId == theatreId && it.startsAt >= from && it.startsAt < until }.sortedBy { it.startsAt }
    }
}

/** show-service `show_seat_maps` collection (Mongo): sold seats grow with `$addToSet`. */
class InMemorySeatMapRepository : SeatMapRepository {
    private val documents = HashMap<String, SeatMap>()
    private val mutex = Mutex()

    override suspend fun save(seatMap: SeatMap) = mutex.withLock {
        documents[seatMap.showId] = seatMap.copy(template = wire(seatMap.template), bookedSeats = seatMap.bookedSeats.sorted().toCollection(LinkedHashSet()))
    }

    override suspend fun find(showId: String): SeatMap? = mutex.withLock { documents[showId] }

    override suspend fun counts(showIds: Collection<String>): Map<String, SeatCounts> = mutex.withLock {
        showIds.mapNotNull { id -> documents[id]?.let { id to it.counts() } }.toMap()
    }

    /** `updateFirst`: a missing document is silently left alone, as in Mongo. */
    override suspend fun markBooked(showId: String, seats: Collection<String>) = mutex.withLock {
        val current = documents[showId] ?: return@withLock
        documents[showId] = current.copy(bookedSeats = LinkedHashSet(current.bookedSeats).apply { addAll(seats) })
    }

    private fun SeatMap.counts() = SeatCounts(
        totalSeats = template.layout.count { it is SeatLayoutCell.Seat },
        bookedSeats = bookedSeats.size,
        minPriceMinor = template.sections.minOfOrNull { it.priceMinor } ?: 0,
    )
}

/**
 * show-service seat holds (Redis): one expiring key per seat, `show:{showId}:seat:{seat}` → bookingId.
 * Lock is all-or-nothing and release is compare-and-delete, both atomic like the real Lua scripts.
 */
class InMemorySeatLockStore(clock: Clock) : SeatLockStore {
    private val keys = ExpiringStore<String>(clock)

    private fun prefix(showId: String) = "show:{$showId}:seat:"

    override suspend fun lockAll(showId: String, seats: Collection<String>, bookingId: String, ttl: Duration): List<String> =
        keys.atomically {
            val ordered = seats.toList()
            val taken = ordered.filter { seat -> get(prefix(showId) + seat).let { it != null && it != bookingId } }
            if (taken.isEmpty()) ordered.forEach { seat -> set(prefix(showId) + seat, bookingId, ttl) }
            taken
        }

    override suspend fun release(showId: String, seats: Collection<String>, bookingId: String) {
        if (seats.isEmpty()) return
        keys.atomically {
            seats.forEach { seat -> if (get(prefix(showId) + seat) == bookingId) delete(prefix(showId) + seat) }
        }
    }

    override suspend fun holders(showId: String): Map<String, String> = keys.atomically {
        liveWithPrefix(prefix(showId)).mapKeys { (key, _) -> key.removePrefix(prefix(showId)) }
    }
}
