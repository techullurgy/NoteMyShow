package com.techullurgy.notemyshow.common.core

/**
 * Pure helpers shared by clients and services so both sides agree on seat semantics.
 */
object SeatLayoutRules {

    /** Max seats a single booking may hold. */
    const val MAX_SEATS_PER_BOOKING = 10

    fun seats(cells: List<SeatLayoutCell>): List<SeatLayoutCell.Seat> =
        cells.filterIsInstance<SeatLayoutCell.Seat>()

    /** Row label shown at the start of every row: first char of any seat's name in that row. */
    fun rowLabels(cells: List<SeatLayoutCell>): Map<Int, String> =
        seats(cells).groupBy { it.row }.mapValues { (_, seats) -> seats.first().name.take(1).uppercase() }

    fun priceOf(seatNames: Collection<String>, cells: List<SeatLayoutCell>, sections: List<SeatSection>): Long {
        val byName = seats(cells).associateBy { it.name }
        return seatNames.sumOf { name ->
            val seat = byName[name] ?: return@sumOf 0L
            sections.sectionForRow(seat.row)?.priceMinor ?: 0L
        }
    }

    /** Returns the requested seats that are unknown or not [SeatState.Available]. */
    fun unavailable(seatNames: Collection<String>, cells: List<SeatLayoutCell>): List<String> {
        val byName = seats(cells).associateBy { it.name }
        return seatNames.filter { byName[it]?.state != SeatState.Available }
    }

    /** Applies a new state to the named seats, leaving every other cell untouched. */
    fun withState(cells: List<SeatLayoutCell>, seatNames: Set<String>, state: SeatState): List<SeatLayoutCell> =
        cells.map { cell ->
            if (cell is SeatLayoutCell.Seat && cell.name in seatNames) cell.copy(state = state) else cell
        }

    /** Seat names as people read them: by row, then seat number ("L7, L8, L12"). */
    fun displayLabel(seatNames: Collection<String>): String =
        seatNames.sortedWith(
            compareBy<String> { it.takeWhile(Char::isLetter) }
                .thenBy { it.dropWhile(Char::isLetter).toIntOrNull() ?: Int.MAX_VALUE },
        ).joinToString()
}
