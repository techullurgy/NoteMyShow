package com.techullurgy.notemyshow.theatre.domain

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.platform.error.DomainException

/**
 * Screen templates are authored explicitly by the client (no server-side guessing), and must be a
 * consistent grid: every cell inside bounds, no overlapping cells, unique seat names, template
 * states only, and price sections that cover every seat row without overlapping.
 */
object SeatLayoutValidator {

    fun validate(layout: SeatLayoutResponse) {
        val problems = linkedMapOf<String, String>()
        val seats = layout.layout.filterIsInstance<SeatLayoutCell.Seat>()

        if (layout.rows !in 1..60 || layout.cols !in 1..80) problems["size"] = "Grid must be 1-60 rows by 1-80 columns"
        if (seats.isEmpty()) problems["layout"] = "Seat layout must be explicitly provided with at least one seat"

        val outside = layout.layout.filter { it.row !in 0 until layout.rows || it.col !in 0 until layout.cols }
        if (outside.isNotEmpty()) problems["bounds"] = "${outside.size} cell(s) fall outside the grid"

        val overlapping = layout.layout.groupBy { it.row to it.col }.filterValues { it.size > 1 }.keys
        if (overlapping.isNotEmpty()) problems["cells"] = "Cells overlap at ${overlapping.take(5).joinToString()}"

        val duplicates = seats.groupBy { it.name }.filterValues { it.size > 1 }.keys
        if (duplicates.isNotEmpty()) problems["names"] = "Duplicate seat names: ${duplicates.take(10).joinToString()}"

        if (seats.any { it.state == SeatState.Booked }) problems["state"] = "Templates cannot contain booked seats"
        if (seats.any { it.rotationDegrees !in -90..90 }) problems["rotation"] = "Seat rotation must be within ±90°"

        validateSections(layout, seats, problems)

        if (problems.isNotEmpty()) throw DomainException.Validation("Invalid seat layout", problems)
    }

    private fun validateSections(layout: SeatLayoutResponse, seats: List<SeatLayoutCell.Seat>, problems: MutableMap<String, String>) {
        if (layout.sections.isEmpty()) {
            problems["sections"] = "At least one price section is required"
            return
        }
        val sorted = layout.sections.sortedBy { it.fromRow }
        if (sorted.any { it.fromRow > it.toRow || it.priceMinor <= 0 }) {
            problems["sections"] = "Each section needs fromRow ≤ toRow and a positive price"
        }
        if (sorted.zipWithNext().any { (a, b) -> b.fromRow <= a.toRow }) problems["sections"] = "Sections overlap"
        val uncovered = seats.map { it.row }.distinct().filter { row -> sorted.none { row in it } }
        if (uncovered.isNotEmpty()) problems["sections"] = "Rows without a price: ${uncovered.sorted().joinToString()}"
    }
}
