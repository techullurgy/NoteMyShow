package com.techullurgy.notemyshow.show.domain

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.SeatLockResult
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.platform.error.ensure
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/** Loads a show's seat map or fails with NOT_FOUND. */
class SeatMapLoader(private val seatMaps: SeatMapRepository) {
    suspend fun load(showId: String): SeatMap = seatMaps.find(showId) ?: throw DomainException.NotFound("Show $showId")
}

/** Seats that can never be sold in this show: unknown, NotAvailable in the template, or already sold. */
internal fun SeatMap.unsellable(seats: Collection<String>): List<String> {
    val byName = template.layout.filterIsInstance<SeatLayoutCell.Seat>().associateBy { it.name }
    return seats.filter { name -> byName[name]?.state != SeatState.Available || name in bookedSeats }
}

/**
 * Step 1 of the booking SAGA. Holds are all-or-nothing and expire on their own, so an abandoned
 * checkout frees its seats even if nobody calls release.
 */
class LockSeatsUseCase(
    private val shows: ShowRepository,
    private val loader: SeatMapLoader,
    private val locks: SeatLockStore,
    private val clock: Clock,
) {
    suspend operator fun invoke(showId: String, bookingId: String, seats: List<String>, ttlSeconds: Long): SeatLockResult {
        val distinct = seats.distinct()
        ensure(distinct.size == seats.size, "seats") { "Duplicate seats in request" }
        ensure(distinct.size in 1..SeatLayoutRules.MAX_SEATS_PER_BOOKING, "seats") {
            "Pick between 1 and ${SeatLayoutRules.MAX_SEATS_PER_BOOKING} seats"
        }
        val show = shows.findById(showId) ?: throw DomainException.NotFound("Show $showId")
        ensure(show.startsAt > clock.now(), "showId") { "This show has already started" }

        val seatMap = loader.load(showId)
        val unsellable = seatMap.unsellable(distinct)
        if (unsellable.isNotEmpty()) return SeatLockResult(false, 0, show.currency, unsellable)

        val ttl = ttlSeconds.seconds.coerceIn(1.minutes, 15.minutes)
        val heldByOthers = locks.lockAll(showId, distinct, bookingId, ttl)
        if (heldByOthers.isNotEmpty()) return SeatLockResult(false, 0, show.currency, heldByOthers)

        val price = SeatLayoutRules.priceOf(distinct, seatMap.template.layout, seatMap.template.sections)
        return SeatLockResult(true, price, show.currency)
    }
}

/**
 * Final SAGA step after a successful payment: the seats become sold for good. A hold that already
 * expired is fine as long as nobody else grabbed the seats meanwhile.
 */
class ConfirmSeatsUseCase(
    private val loader: SeatMapLoader,
    private val seatMaps: SeatMapRepository,
    private val locks: SeatLockStore,
) {
    suspend operator fun invoke(showId: String, bookingId: String, seats: List<String>) {
        val seatMap = loader.load(showId)
        val holders = locks.holders(showId)
        val lost = seatMap.unsellable(seats) + seats.filter { seat -> holders[seat].let { it != null && it != bookingId } }
        if (lost.isNotEmpty()) throw DomainException.SeatsUnavailable(lost.distinct())
        seatMaps.markBooked(showId, seats)
        locks.release(showId, seats, bookingId)
    }
}

/** Compensation: frees seats held by [bookingId]; holds owned by other bookings are untouched. */
class ReleaseSeatsUseCase(private val locks: SeatLockStore) {
    suspend operator fun invoke(showId: String, bookingId: String, seats: List<String>) =
        locks.release(showId, seats, bookingId)
}
