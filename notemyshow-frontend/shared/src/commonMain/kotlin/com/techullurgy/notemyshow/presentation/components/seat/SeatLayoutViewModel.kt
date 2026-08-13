package com.techullurgy.notemyshow.presentation.components.seat

import androidx.lifecycle.ViewModel
import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class SeatLayoutViewModel: ViewModel() {
    val state: StateFlow<SeatLayoutState> field = MutableStateFlow(SeatLayoutState())

    fun initWith(cells: List<SeatLayoutCell>) {
        val rows = cells.maxBy { it.row }.row + 1
        val cols = cells.maxBy { it.col }.col + 1

        val rowIds = cells
            .filterIsInstance<SeatLayoutCell.Seat>()
            .associate {
                it.row to it.name.first().uppercase()
            }

        state.update {
            it.copy(
                rows = rows,
                cols = cols,
                seatCells = cells,
                rowIds = rowIds
            )
        }
    }

    fun onAction(action: SeatLayoutAction) {
        when(action) {
            SeatLayoutAction.OnDragEnd -> {
                // shouldShowMiniLayout = false
                state.update {
                    it.copy(shouldShowMiniLayout = false)
                }
            }

            SeatLayoutAction.OnDragStart -> {
                // shouldShowMiniLayout = true
                state.update {
                    it.copy(shouldShowMiniLayout = true)
                }
            }

            is SeatLayoutAction.OnDragging -> {
                // Update Scroll Position
                state.update {
                    it.copy(
                        scrollPosition = action.position * -1f,
                        offsetPosition = action.position
                    )
                }
            }

            is SeatLayoutAction.OnSeatSelect -> {
                // If seat is already selected, unselect the seat
                // else select that seat

                // Update Prices, SelectedSeatCount etc.,
            }

            is SeatLayoutAction.OnContentSizeChange -> {
                // Change Content Size
                state.update {
                    it.copy(
                        contentSize = action.newSize
                    )
                }
            }

            is SeatLayoutAction.OnViewportSizeChange -> {
                // Change Viewport Size
                state.update {
                    it.copy(
                        viewportSize = action.newSize
                    )
                }
            }
        }
    }
}
