package com.techullurgy.notemyshow.feature.booking.domain

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.testutil.Fixtures.seat
import kotlin.test.Test
import kotlin.test.assertEquals

class SeatSelectionPolicyEdgeTest {
    private val policy = SeatSelectionPolicy()

    // Row A (row 0): A1 A2 A3 _ A4 A5(NotAvailable) A6     Row B (row 1): B1..B4, listed out of order
    private val a = listOf(
        seat(0, 0, "A1"), seat(0, 1, "A2"), seat(0, 2, "A3"), SeatLayoutCell.EmptySpace(0, 3),
        seat(0, 4, "A4"), seat(0, 5, "A5", SeatState.NotAvailable), seat(0, 6, "A6"),
    )
    private val b = listOf(seat(1, 3, "B4"), seat(1, 0, "B1"), seat(1, 2, "B3"), seat(1, 1, "B2"))
    private val cells = a + b
    private fun cell(name: String) = cells.filterIsInstance<SeatLayoutCell.Seat>().first { it.name == name }

    @Test
    fun unsellableSeatsIgnoreTapsAndKeepTheSelection() {
        assertEquals(setOf("A1"), policy.onSeatTapped(cells, setOf("A1"), 2, cell("A5")))
    }

    @Test
    fun fillingNeverCrossesIntoAnotherRowAndFollowsColumnOrder() {
        assertEquals(setOf("B2", "B3", "B4"), policy.onSeatTapped(cells, emptySet(), 4, cell("B2")))
    }

    @Test
    fun fillingStopsAtTheEndOfTheRow() {
        assertEquals(setOf("A6"), policy.onSeatTapped(cells, emptySet(), 3, cell("A6")))
    }

    @Test
    fun fillingStopsAtNotAvailableSeats() {
        assertEquals(setOf("A4"), policy.onSeatTapped(cells, emptySet(), 3, cell("A4")))
    }

    @Test
    fun fillingStopsAtAlreadySelectedSeats() {
        assertEquals(setOf("A3", "A1", "A2"), policy.onSeatTapped(cells, setOf("A3"), 4, cell("A1")))
    }

    @Test
    fun singleSeatQuantityMovesTheSelection() {
        assertEquals(setOf("B1"), policy.onSeatTapped(cells, emptySet(), 1, cell("B1")))
        assertEquals(setOf("B3"), policy.onSeatTapped(cells, setOf("B1"), 1, cell("B3")))
    }

    @Test
    fun selectionAcrossRowsIsAllowed() {
        assertEquals(setOf("A1", "B1"), policy.onSeatTapped(cells, setOf("A1"), 2, cell("B1")))
    }

    @Test
    fun deselectingTheOnlySeatEmptiesTheSelection() {
        assertEquals(emptySet(), policy.onSeatTapped(cells, setOf("A6"), 1, cell("A6")))
    }

    @Test
    fun raisingOrKeepingTheQuantityKeepsEverySeat() {
        assertEquals(setOf("A1", "A2"), policy.onQuantityChanged(listOf("A1", "A2"), 5))
        assertEquals(setOf("A1", "A2"), policy.onQuantityChanged(listOf("A1", "A2"), 2))
        assertEquals(emptySet(), policy.onQuantityChanged(emptyList(), 3))
    }
}
