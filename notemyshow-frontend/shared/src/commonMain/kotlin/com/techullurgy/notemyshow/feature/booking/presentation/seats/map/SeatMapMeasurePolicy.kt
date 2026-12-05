package com.techullurgy.notemyshow.feature.booking.presentation.seats.map

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatSection
import kotlin.math.roundToInt

/**
 * Measures every seat once at a fixed cell size, then places by grid position.
 * The pan offset is read only inside the placement block, so panning re-places children
 * without re-measuring or recomposing them.
 */
internal class SeatMapMeasurePolicy(
    private val metrics: SeatMapMetrics,
    private val seats: List<SeatLayoutCell.Seat>,
    private val labelRows: List<Int>,
    private val sections: List<SeatSection>,
    private val state: SeatMapState,
) : MultiContentMeasurePolicy {

    override fun MeasureScope.measure(measurables: List<List<Measurable>>, constraints: Constraints): MeasureResult {
        val (labelMeasurables, headerMeasurables, seatMeasurables) = measurables
        val cell = Constraints.fixed(metrics.cell, metrics.cell)
        val labelPlaceables = labelMeasurables.map { it.measure(Constraints.fixed(metrics.labelWidth, metrics.cell)) }
        val seatPlaceables = seatMeasurables.map { it.measure(cell) }

        val content = metrics.contentSize
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else content.width
        val height = content.height.coerceIn(constraints.minHeight, constraints.maxHeight)
        val headerPlaceables = headerMeasurables.map {
            it.measure(Constraints(maxWidth = width - metrics.gridLeft, maxHeight = metrics.headerHeight))
        }

        // Sizes are read by gestures/minimap only (never by composition), so this is not a backwards write.
        state.viewport = IntSize(width, height)
        state.content = content

        // Narrow layouts are centred instead of pinned to the left.
        val centering = ((width - content.width) / 2).coerceAtLeast(0)

        return layout(width, height) {
            val offset = state.clampedOffset()
            val dx = offset.x.roundToInt() + centering
            val dy = offset.y.roundToInt()

            seatPlaceables.forEachIndexed { index, placeable ->
                val seat = seats[index]
                placeable.place(metrics.colLeft(seat.col) + dx, metrics.rowTop(seat.row) + dy)
            }
            headerPlaceables.forEachIndexed { index, placeable ->
                val top = metrics.headerTop(sections[index].fromRow) + (metrics.headerHeight - placeable.height) / 2
                // Headers stay readable: pinned next to the label column, scrolling only vertically.
                placeable.place(metrics.gridLeft + centering, top + dy, zIndex = 1f)
            }
            labelPlaceables.forEachIndexed { index, placeable ->
                placeable.place(0, metrics.rowTop(labelRows[index]) + dy, zIndex = 2f)
            }
        }
    }
}
