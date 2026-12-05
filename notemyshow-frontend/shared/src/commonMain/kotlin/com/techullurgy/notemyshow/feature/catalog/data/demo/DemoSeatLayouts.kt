package com.techullurgy.notemyshow.feature.catalog.data.demo

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatSection
import com.techullurgy.notemyshow.common.core.SeatState
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Auditorium templates exercising every feature of the compact seat format:
 * aisles (EmptySpace), per-seat rotation (curved rows angle towards the screen),
 * NotAvailable gaps, and price sections by row range.
 */
object DemoSeatLayouts {

    class Template(val rows: Int, val cols: Int, val cells: List<SeatLayoutCell>, val sections: List<SeatSection>) {
        val seatCount: Int = cells.count { it is SeatLayoutCell.Seat }
    }

    /** Large hall: recliners at the back (top), wide aisles, screen at the bottom. */
    val grand: Template = build(
        rows = 14, cols = 26,
        aisles = setOf(5, 20),
        sections = listOf(
            SeatSection("recliner", "Recliner", 45_000, 0, 1),
            SeatSection("prime", "Prime", 25_000, 2, 7),
            SeatSection("classic", "Classic", 18_000, 8, 13),
        ),
        curveDegrees = 0,
        blocked = { r, c -> r <= 1 && c % 2 == 1 },
    )

    /** IMAX: curved rows where edge seats rotate up to ±18° towards the screen centre. */
    val curved: Template = build(
        rows = 18, cols = 34,
        aisles = setOf(8, 25),
        sections = listOf(
            SeatSection("imax-prime", "IMAX Prime", 52_000, 0, 5),
            SeatSection("imax", "IMAX", 38_000, 6, 17),
        ),
        curveDegrees = 18,
        blocked = { r, c -> r >= 15 && (c < 3 || c > 30) },
    )

    /** Boutique lounge: few, wide seats. */
    val lounge: Template = build(
        rows = 6, cols = 12,
        aisles = setOf(5, 6),
        sections = listOf(SeatSection("gold", "Gold Lounge", 85_000, 0, 5)),
        curveDegrees = 0,
        blocked = { _, _ -> false },
    )

    fun forScreen(screenIndex: Int): Template = when (screenIndex % 3) {
        0 -> grand
        1 -> curved
        else -> lounge
    }

    private fun build(
        rows: Int,
        cols: Int,
        aisles: Set<Int>,
        sections: List<SeatSection>,
        curveDegrees: Int,
        blocked: (Int, Int) -> Boolean,
    ): Template {
        val center = (cols - 1) / 2f
        val cells = buildList {
            for (row in 0 until rows) {
                val letter = ('A' + (rows - 1 - row)) // back rows get the last letters, like real halls
                var number = 1
                for (col in 0 until cols) {
                    if (col in aisles || blocked(row, col)) {
                        add(SeatLayoutCell.EmptySpace(row, col))
                        continue
                    }
                    val rotation = if (curveDegrees == 0) 0 else (((col - center) / center) * curveDegrees).roundToInt()
                    add(SeatLayoutCell.Seat(row, col, "$letter${number++}", rotation, SeatState.Available))
                }
            }
        }
        return Template(rows, cols, cells, sections)
    }

    /** Deterministic "already booked" pattern so a show looks realistically busy. */
    fun occupancy(cells: List<SeatLayoutCell>, seed: Int, ratio: Float): List<SeatLayoutCell> = cells.map { cell ->
        if (cell !is SeatLayoutCell.Seat) return@map cell
        val hash = abs((cell.name.hashCode() * 31 + seed) % 100)
        when {
            hash < (ratio * 100).toInt() -> cell.copy(state = SeatState.Booked)
            hash == 99 -> cell.copy(state = SeatState.NotAvailable)
            else -> cell
        }
    }
}
