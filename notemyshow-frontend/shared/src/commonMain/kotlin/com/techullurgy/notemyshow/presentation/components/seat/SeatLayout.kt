package com.techullurgy.notemyshow.presentation.components.seat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatState

internal const val SEAT_LAYOUT_CELL_POINT_SIZE_DP = 28
internal const val SEAT_LAYOUT_CELL_GAP_SIZE_DP = 8

@Composable
internal fun SeatLayout(
    cells: List<SeatLayoutCell>
) {
    val viewModel = remember { SeatLayoutViewModel() }

    LaunchedEffect(cells) {
        viewModel.initWith(cells)
    }

    val state by viewModel.state.collectAsStateWithLifecycle()

    Box {
        if(state.seatCells.isNotEmpty()) {
            SeatMainLayout(
                rows = state.rows,
                cols = state.cols,
                cells = state.seatCells,
                rowIds = state.rowIds,
                viewportSize = state.viewportSize,
                contentSize = state.contentSize,
                offsetPositionProvider = { state.offsetPosition },
                onScrollStart = { viewModel.onAction(SeatLayoutAction.OnDragStart) },
                onScrollEnd = { viewModel.onAction(SeatLayoutAction.OnDragEnd) },
                onOffsetPositionChange = { viewModel.onAction(SeatLayoutAction.OnDragging(it)) },
                onContentSizeChange = { viewModel.onAction(SeatLayoutAction.OnContentSizeChange(it)) },
                onViewportSizeChange = { viewModel.onAction(SeatLayoutAction.OnViewportSizeChange(it)) },
                rowIdContent = { rowId ->
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(rowId)
                    }
                }
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.Red)
                )
            }

            AnimatedVisibility(
                visible = state.shouldShowMiniLayout
            ) {
                SeatMiniLayout(
                    rows = state.rows,
                    cols = state.cols,
                    cells = state.seatCells,
                    contentSizeProvider = { state.contentSize },
                    viewportSizeProvider = { state.viewportSize },
                    scrollPositionProvider = { state.scrollPosition },
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.Red)
                    )
                }
            }
        }
    }
}

@Composable
@Preview
private fun SeatLayoutPreview() {
    Box(Modifier.fillMaxSize()) {
        SeatLayout(
            cells = List(2000) {
                val row = it / 45
                val col = it % 45
                if(it % 2 == 0) {
                    SeatLayoutCell.EmptySpace(row, col)
                } else {
                    SeatLayoutCell.Seat(
                        row = row,
                        col = col,
                        name = "${Char('A'.code + (it%10))}",
                        rotationDegrees = 90,
                        state = SeatState.Available
                    )
                }
            }
        )
    }
}