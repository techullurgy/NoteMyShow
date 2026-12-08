package com.techullurgy.notemyshow.feature.booking.presentation.seats.map

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.core.SeatSection

/**
 * Pure geometry of a seat grid in pixels, shared by the main map's measure policy and the minimap,
 * so both agree on where every row/column sits.
 *
 * A pricing section that starts at a row reserves a header band above that row.
 */
internal class SeatMapMetrics(
    val rows: Int,
    val cols: Int,
    sections: List<SeatSection>,
    density: Density,
) {
    val cell: Int = with(density) { CELL.roundToPx() }
    val gap: Int = with(density) { GAP.roundToPx() }
    val labelWidth: Int = with(density) { LABEL_WIDTH.roundToPx() }
    val headerHeight: Int = with(density) { SECTION_HEADER.roundToPx() }

    /** Section header bands, keyed by the row they sit above. */
    val headerRows: Set<Int> = sections.map { it.fromRow }.toSet()

    private val rowTops: IntArray = IntArray(rows).also { tops ->
        var y = 0
        for (row in 0 until rows) {
            if (row in headerRows) y += headerHeight
            tops[row] = y
            y += cell + gap
        }
    }

    val gridLeft: Int get() = labelWidth + gap

    val contentSize: IntSize = IntSize(
        width = gridLeft + cols * (cell + gap),
        height = if (rows == 0) 0 else rowTops[rows - 1] + cell,
    )

    fun rowTop(row: Int): Int = rowTops[row]

    fun colLeft(col: Int): Int = gridLeft + col * (cell + gap)

    fun headerTop(row: Int): Int = rowTops[row] - headerHeight

    companion object {
        val CELL = 28.dp
        val GAP = 6.dp
        val LABEL_WIDTH = 22.dp
        val SECTION_HEADER = 30.dp
    }
}
