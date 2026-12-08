package com.techullurgy.notemyshow.feature.booking.domain

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatState

/**
 * Quantity-first selection, as users expect from cinema booking apps:
 * the user picks "how many seats" and a tap fills that many adjacent seats in the row.
 *
 *  - Tapping a selected seat deselects just that seat.
 *  - With room left, a tap fills the remaining count rightwards from the tapped seat,
 *    stopping at aisles, booked or unavailable seats.
 *  - When the selection is already full, a tap starts a fresh selection at that seat.
 */
class SeatSelectionPolicy {

    fun onSeatTapped(
        cells: List<SeatLayoutCell>,
        selected: Set<String>,
        quantity: Int,
        tapped: SeatLayoutCell.Seat,
    ): Set<String> {
        if (tapped.state != SeatState.Available) return selected
        if (tapped.name in selected) return selected - tapped.name

        val base = if (selected.size >= quantity) emptySet() else selected
        val needed = quantity - base.size
        return base + contiguousFrom(cells, tapped, base, needed)
    }

    /** Trims a selection when the user lowers the quantity (keeps the earliest picks). */
    fun onQuantityChanged(selected: List<String>, quantity: Int): Set<String> = selected.take(quantity).toSet()

    private fun contiguousFrom(
        cells: List<SeatLayoutCell>,
        start: SeatLayoutCell.Seat,
        alreadySelected: Set<String>,
        needed: Int,
    ): List<String> {
        val row = cells.filter { it.row == start.row }.sortedBy { it.col }
        val startIndex = row.indexOfFirst { it.col == start.col }
        val picked = mutableListOf<String>()
        for (cell in row.drop(startIndex)) {
            if (picked.size == needed) break
            if (cell !is SeatLayoutCell.Seat || cell.state != SeatState.Available) break
            if (cell.name in alreadySelected) break
            picked += cell.name
        }
        return picked
    }
}
