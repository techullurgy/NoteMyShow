package com.techullurgy.notemyshow.presentation.components.seat

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.techullurgy.notemyshow.common.core.SeatLayoutCell

data class SeatLayoutState(
    val rows: Int = 0,
    val cols: Int = 0,
    val rowIds: Map<Int, String> = emptyMap(),
    val seatCells: List<SeatLayoutCell> = emptyList(),
    val shouldShowMiniLayout: Boolean = false,
    val scrollPosition: Offset = Offset.Zero,
    val offsetPosition: Offset = Offset.Zero,
    val viewportSize: IntSize = IntSize.Zero,
    val contentSize: IntSize = IntSize.Zero
)