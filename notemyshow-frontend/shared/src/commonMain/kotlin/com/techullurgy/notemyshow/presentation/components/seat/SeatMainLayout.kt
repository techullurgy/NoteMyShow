package com.techullurgy.notemyshow.presentation.components.seat

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.IntSize
import com.techullurgy.notemyshow.common.core.SeatLayoutCell

@Composable
internal fun SeatMainLayout(
    rows: Int,
    cols: Int,
    rowIds: Map<Int, String>,
    cells: List<SeatLayoutCell>,
    viewportSize: IntSize,
    contentSize: IntSize,
    offsetPositionProvider: () -> Offset,
    onScrollStart: () -> Unit,
    onScrollEnd: () -> Unit,
    onOffsetPositionChange: (Offset) -> Unit,
    onContentSizeChange: (IntSize) -> Unit,
    onViewportSizeChange: (IntSize) -> Unit,
    rowIdContent: @Composable (rowId: String) -> Unit,
    seatContent: @Composable (seat: SeatLayoutCell.Seat) -> Unit
) {
    val rowIdContents: List<@Composable () -> Unit> = (0 until rows).toList().map { row ->
        val value = rowIds[row]
        if(value == null) {
            { Spacer(Modifier) }
        } else {
            { rowIdContent(value) }
        }
    }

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
        contents = rowIdContents + seatContents,
        modifier = Modifier
            .clipToBounds()
            .seatLayoutScrollPointerInput(
                viewportSize = viewportSize,
                contentSize = contentSize,
                onScrollStart = onScrollStart,
                onScrollEnd = onScrollEnd,
                onOffsetPositionChange = onOffsetPositionChange
            ),
        measurePolicy = SeatMainLayoutMultiContentMeasurePolicy(
            rows = rows,
            cols = cols,
            offsetPositionProvider = offsetPositionProvider,
            onContentSizeChange = onContentSizeChange,
            onViewportSizeChange = onViewportSizeChange
        )
    )
}