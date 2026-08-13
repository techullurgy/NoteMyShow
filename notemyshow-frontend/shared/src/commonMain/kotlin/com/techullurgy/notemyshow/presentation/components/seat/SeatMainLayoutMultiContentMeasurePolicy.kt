package com.techullurgy.notemyshow.presentation.components.seat

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

internal data class SeatMainLayoutMultiContentMeasurePolicy(
    private val rows: Int,
    private val cols: Int,
    private val offsetPositionProvider: () -> Offset,
    private val onContentSizeChange: (IntSize) -> Unit,
    private val onViewportSizeChange: (IntSize) -> Unit
): MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints
    ): MeasureResult {
        val rowIdMeasurables = measurables.take(rows)
        val seatsMeasurables = measurables.drop(rows)

        val pointSize = SEAT_LAYOUT_CELL_POINT_SIZE_DP.dp.roundToPx()
        val pointGap = SEAT_LAYOUT_CELL_GAP_SIZE_DP.dp.roundToPx()

        val seatConstraints = Constraints.fixed(pointSize, pointSize)
        val seatsPlaceables = seatsMeasurables.map { it.first().measure(seatConstraints) }

        val rowIdIntrinsicMaxWidth = rowIdMeasurables.map { it.first().maxIntrinsicWidth(seatsPlaceables.first().height) }.maxBy { it }

        val rowIdPlaceables = rowIdMeasurables.map {
            it.first().measure(
                Constraints.fixed(rowIdIntrinsicMaxWidth, pointSize)
            )
        }

        val contentSize = calculateSeatLayoutContentSize(
            rowIdPlaceables = rowIdPlaceables,
            seatsPlaceables = seatsPlaceables,
            pointSize = pointSize,
            pointGap = pointGap
        ).also {
            onContentSizeChange(it)
        }

        val width = minOf(constraints.maxWidth, contentSize.width)
        val height = minOf(constraints.maxHeight, contentSize.height)

        onViewportSizeChange(IntSize(width, height))
        return layout(width, height) {
            var seatIndex = 0

            val positionX = offsetPositionProvider().x.toInt()
            val positionY = offsetPositionProvider().y.toInt()

            var x = positionX
            var y = positionY

            for (row in 0 until rows) {
                val rowId = rowIdPlaceables[row]
                rowId.place(x = 0, y = y, zIndex = 100f)

                x += (rowId.width + pointGap)

                @Suppress("UNUSED")
                for(o in 0 until cols) {
                    if(seatIndex < seatsPlaceables.size) {
                        val seat = seatsPlaceables[seatIndex++]
                        seat.place(x = x, y = y)
                        x += (seat.width + pointGap)
                    } else break
                }

                x = positionX
                y += (rowId.height + pointGap)
            }
        }
    }

    private fun calculateSeatLayoutContentSize(
        rowIdPlaceables: List<Placeable>,
        seatsPlaceables: List<Placeable>,
        pointSize: Int,
        pointGap: Int,
    ): IntSize {
        val totalWidth = rowIdPlaceables.first().width + seatsPlaceables.take(cols).sumOf { it.width } + (pointGap * cols)
        val totalHeight = (rows * pointSize) + (pointGap * (rows - 1))
        return IntSize(totalWidth, totalHeight)
    }
}