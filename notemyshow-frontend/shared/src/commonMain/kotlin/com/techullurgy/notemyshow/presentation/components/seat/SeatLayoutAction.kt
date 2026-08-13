package com.techullurgy.notemyshow.presentation.components.seat

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize

sealed interface SeatLayoutAction {
    data object OnDragStart: SeatLayoutAction
    data object OnDragEnd: SeatLayoutAction
    data class OnDragging(val position: Offset): SeatLayoutAction
    data class OnContentSizeChange(val newSize: IntSize): SeatLayoutAction
    data class OnViewportSizeChange(val newSize: IntSize): SeatLayoutAction
    data class OnSeatSelect(val id: String): SeatLayoutAction
}