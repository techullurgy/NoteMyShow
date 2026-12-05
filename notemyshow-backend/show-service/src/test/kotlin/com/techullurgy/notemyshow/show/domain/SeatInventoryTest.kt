package com.techullurgy.notemyshow.show.domain

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.platform.error.DomainException
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class SeatInventoryTest {
    private val clock = FixedClock(Instant.parse("2026-12-05T10:00:00Z"))
    private val shows = InMemoryShows()
    private val maps = InMemorySeatMaps()
    private val locks = InMemoryLocks()
    private val loader = SeatMapLoader(maps)
    private val lock = LockSeatsUseCase(shows, loader, locks, clock)
    private val confirm = ConfirmSeatsUseCase(loader, maps, locks)
    private val layout = GetSeatLayoutUseCase(shows, loader, locks)

    @BeforeTest
    fun setUp() = runTest {
        shows.insertIfAbsent(Show("s1", "m1", "t1", "t1-s1", "Audi 1", clock.now + 3.hours, "2D", "Tamil"))
        maps.save(SeatMap("s1", smallLayout(), bookedSeats = setOf("A3")))
    }

    @Test
    fun locksAndPricesFreeSeats() = runTest {
        val result = lock("s1", "b1", listOf("A1", "A2"), 480)
        assertTrue(result.locked)
        assertEquals(40_000, result.priceMinor)
        assertEquals(mapOf("A1" to "b1", "A2" to "b1"), locks.holders("s1"))
    }

    @Test
    fun soldBlockedAndUnknownSeatsAreRejectedWithoutHolding() = runTest {
        val result = lock("s1", "b1", listOf("A1", "A3", "A4", "Z9"), 480)
        assertFalse(result.locked)
        assertEquals(listOf("A3", "A4", "Z9"), result.unavailableSeats)
        assertTrue(locks.holders("s1").isEmpty())
    }

    @Test
    fun holdsAreAllOrNothingAcrossBookings() = runTest {
        lock("s1", "b1", listOf("A2"), 480)
        val second = lock("s1", "b2", listOf("A1", "A2"), 480)
        assertFalse(second.locked)
        assertEquals(listOf("A2"), second.unavailableSeats)
        assertEquals(mapOf("A2" to "b1"), locks.holders("s1"), "A1 must not stay held by b2")
    }

    @Test
    fun startedShowsCannotBeBooked() = runTest {
        clock.now = clock.now + 4.hours
        assertFailsWith<DomainException.Validation> { lock("s1", "b1", listOf("A1"), 480) }
    }

    @Test
    fun otherPeoplesHoldsReadAsBookedInTheLayout() = runTest {
        lock("s1", "b1", listOf("A1"), 480)
        val states = layout("s1").layout.layout.filterIsInstance<SeatLayoutCell.Seat>().associate { it.name to it.state }
        assertEquals(SeatState.Booked, states["A1"])
        assertEquals(SeatState.Available, states["A2"])
        assertEquals(SeatState.Booked, states["A3"])
        assertEquals(SeatState.NotAvailable, states["A4"])
    }

    @Test
    fun confirmSellsSeatsAndDropsHolds() = runTest {
        lock("s1", "b1", listOf("A1", "A2"), 480)
        confirm("s1", "b1", listOf("A1", "A2"))
        assertEquals(setOf("A1", "A2", "A3"), maps.maps.getValue("s1").bookedSeats)
        assertTrue(locks.holders("s1").isEmpty())
    }

    @Test
    fun confirmAfterExpiryStillWorksWhenSeatsAreFree() = runTest {
        confirm("s1", "b1", listOf("A1"))
        assertTrue("A1" in maps.maps.getValue("s1").bookedSeats)
    }

    @Test
    fun confirmFailsWhenSomeoneElseHoldsTheSeat() = runTest {
        lock("s1", "b2", listOf("A1"), 480)
        val error = assertFailsWith<DomainException.SeatsUnavailable> { confirm("s1", "b1", listOf("A1", "A2")) }
        assertEquals(listOf("A1"), error.seats)
    }

    @Test
    fun releaseOnlyFreesTheOwnersHolds() = runTest {
        lock("s1", "b1", listOf("A1"), 480)
        ReleaseSeatsUseCase(locks)("s1", "b2", listOf("A1"))
        assertEquals(mapOf("A1" to "b1"), locks.holders("s1"))
    }
}
