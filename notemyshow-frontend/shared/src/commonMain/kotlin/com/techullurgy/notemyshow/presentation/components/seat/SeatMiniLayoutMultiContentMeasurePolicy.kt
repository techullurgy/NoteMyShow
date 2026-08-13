package com.techullurgy.notemyshow.presentation.components.seat

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

internal data class SeatMiniLayoutMultiContentMeasurePolicy(
    private val rows: Int,
    private val cols: Int,
): MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints
    ): MeasureResult {

        val pointSize = SEAT_LAYOUT_CELL_POINT_SIZE_DP.dp.roundToPx()
        val pointGap = SEAT_LAYOUT_CELL_GAP_SIZE_DP.dp.roundToPx()

        val seatConstraints = Constraints.fixed(pointSize, pointSize)
        val seatsPlaceables = measurables.map { it.first().measure(seatConstraints) }

        return layout(constraints.maxWidth, constraints.maxHeight) {
            var seatIndex = 0
            var y = 0

            repeat (rows) {
                var x = 0
                @Suppress("UNUSED")
                for(o in 0 until cols) {
                    if(seatIndex < seatsPlaceables.size) {
                        val seat = seatsPlaceables[seatIndex++]
                        seat.placeRelative(x = x, y = y)
                        x += (seat.width + pointGap)
                    } else break
                }
                y += (pointSize + pointGap)
            }
        }
    }
}