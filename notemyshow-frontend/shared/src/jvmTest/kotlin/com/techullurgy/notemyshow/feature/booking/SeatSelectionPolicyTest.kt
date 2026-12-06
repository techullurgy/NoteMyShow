package com.techullurgy.notemyshow.feature.booking

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.feature.booking.domain.SeatSelectionPolicy
import com.techullurgy.notemyshow.testutil.Fixtures
import kotlin.test.Test
import kotlin.test.assertEquals

class SeatSelectionPolicyTest {
    private val policy = SeatSelectionPolicy()
    private val cells = Fixtures.row
    private fun seat(name: String) = cells.filterIsInstance<SeatLayoutCell.Seat>().first { it.name == name }

    @Test
    fun tapFillsContiguousSeatsToTheRight() {
        assertEquals(setOf("A4", "A5", "A6"), policy.onSeatTapped(cells, emptySet(), 3, seat("A4")))
    }

    @Test
    fun fillingStopsAtBookedSeatsAndAisles() {
        assertEquals(setOf("A1"), policy.onSeatTapped(cells, emptySet(), 3, seat("A1")))
        assertEquals(setOf("A3"), policy.onSeatTapped(cells, emptySet(), 3, seat("A3")))
    }

    @Test
    fun remainingCountIsFilledAfterPartialSelection() {
        assertEquals(setOf("A1", "A4", "A5"), policy.onSeatTapped(cells, setOf("A1"), 3, seat("A4")))
    }

    @Test
    fun tappingSelectedSeatDeselectsIt() {
        assertEquals(setOf("A4"), policy.onSeatTapped(cells, setOf("A4", "A5"), 2, seat("A5")))
    }

    @Test
    fun fullSelectionRestartsFromTappedSeat() {
        assertEquals(setOf("A5", "A6"), policy.onSeatTapped(cells, setOf("A3", "A4"), 2, seat("A5")))
    }

    @Test
    fun bookedSeatsCannotBeSelected() {
        assertEquals(emptySet(), policy.onSeatTapped(cells, emptySet(), 2, seat("A2")))
    }

    @Test
    fun loweringQuantityKeepsEarliestPicks() {
        assertEquals(setOf("A4", "A5"), policy.onQuantityChanged(listOf("A4", "A5", "A6"), 2))
    }
}
