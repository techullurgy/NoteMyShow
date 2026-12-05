package com.techullurgy.notemyshow.feature.booking.presentation.seats.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatSection

/**
 * Pannable cinema seat map.
 *
 * - Cells are placed by their (row, col); [SeatLayoutCell.EmptySpace] cells are aisles and emit nothing.
 * - Row labels stay pinned to the left edge while the grid pans horizontally.
 * - Each pricing section gets a header band above its first row.
 * - A minimap fades in while the user pans (drag or fling).
 */
@Composable
fun SeatMap(
    rows: Int,
    cols: Int,
    cells: List<SeatLayoutCell>,
    sections: List<SeatSection>,
    selected: Set<String>,
    onSeatClick: (SeatLayoutCell.Seat) -> Unit,
    state: SeatMapState,
    modifier: Modifier = Modifier,
    sectionHeader: @Composable (SeatSection) -> Unit,
    rowLabel: @Composable (String) -> Unit,
) {
    val density = LocalDensity.current
    val metrics = remember(rows, cols, sections, density) { SeatMapMetrics(rows, cols, sections, density) }
    val seats = remember(cells) { SeatLayoutRules.seats(cells) }
    val labels = remember(cells) { SeatLayoutRules.rowLabels(cells).toList().sortedBy { it.first } }
    val headers = remember(sections) { sections.sortedBy { it.fromRow } }

    Box(modifier) {
        Layout(
            contents = listOf(
                { for ((_, label) in labels) rowLabel(label) },
                { for (section in headers) key(section.id) { sectionHeader(section) } },
                {
                    for (seat in seats) key(seat.row, seat.col) {
                        SeatCell(seat = seat, selected = seat.name in selected, onClick = { onSeatClick(seat) })
                    }
                },
            ),
            modifier = Modifier.clipToBounds().seatMapGestures(state),
            measurePolicy = remember(metrics, seats, labels, headers, state) {
                SeatMapMeasurePolicy(metrics, seats, labels.map { it.first }, headers, state)
            },
        )

        AnimatedVisibility(
            visible = state.isPanning,
            enter = fadeIn() + scaleIn(initialScale = 0.9f, transformOrigin = TransformOrigin(1f, 0f)),
            exit = fadeOut() + scaleOut(targetScale = 0.9f, transformOrigin = TransformOrigin(1f, 0f)),
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        ) {
            SeatMiniMap(metrics = metrics, seats = seats, selected = selected, state = state)
        }
    }
}
