package com.techullurgy.notemyshow.presentation.components.seat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.techullurgy.notemyshow.common.core.SeatLayoutCell

private const val SEAT_MINI_LAYOUT_ZOOM_FACTOR = 0.2f

@Composable
internal fun SeatMiniLayout(
    rows: Int,
    cols: Int,
    cells: List<SeatLayoutCell>,
    contentSizeProvider: () -> IntSize,
    viewportSizeProvider: () -> IntSize,
    scrollPositionProvider: () -> Offset,
    seatContent: @Composable (seat: SeatLayoutCell.Seat) -> Unit
) {
    val seatContents: List<@Composable () -> Unit> = cells.map {
        when(it) {
            is SeatLayoutCell.EmptySpace -> {
                { Spacer(Modifier) }
            }
            is SeatLayoutCell.Seat -> {
                { seatContent(it) }
            }
        }
    }

    Layout(
        contents = seatContents,
        measurePolicy = SeatMiniLayoutMultiContentMeasurePolicy(rows, cols),
        modifier = Modifier
            .layout { measurable, _ ->
                val contentSize = contentSizeProvider()
                val placeable = measurable.measure(
                    Constraints.fixed(
                        (contentSize.width * SEAT_MINI_LAYOUT_ZOOM_FACTOR).toInt(),
                        (contentSize.height * SEAT_MINI_LAYOUT_ZOOM_FACTOR).toInt()
                    )
                )
                layout(placeable.width, placeable.height) {
                    placeable.place(0, 0)
                }
            }
            .background(Color.Green)
            .drawBehind {
                val viewPort = viewportSizeProvider()
                val scrollPosition = scrollPositionProvider()

                drawRect(
                    color = Color.Blue,
                    topLeft = scrollPosition * SEAT_MINI_LAYOUT_ZOOM_FACTOR,
                    size = viewPort.toSize() * SEAT_MINI_LAYOUT_ZOOM_FACTOR,
                    style = Stroke(2.dp.toPx())
                )
            }
            .graphicsLayer {
                scaleX = SEAT_MINI_LAYOUT_ZOOM_FACTOR
                scaleY = SEAT_MINI_LAYOUT_ZOOM_FACTOR
                transformOrigin = TransformOrigin(0f, 0f)
            }
    )
}