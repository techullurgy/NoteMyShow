package com.techullurgy.notemyshow.feature.booking.presentation.seats.map

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.core.designsystem.theme.NmsTheme

private val MiniWidth = 132.dp

/**
 * Overview of the whole hall with the visible viewport outlined. Seats are cached as paths per
 * colour; only the viewport rectangle is redrawn as the user pans.
 */
@Composable
internal fun SeatMiniMap(
    metrics: SeatMapMetrics,
    seats: List<SeatLayoutCell.Seat>,
    selected: Set<String>,
    state: SeatMapState,
    modifier: Modifier = Modifier,
) {
    val colors = NmsTheme.extended
    val accent = MaterialTheme.colorScheme.primary
    val content = metrics.contentSize
    if (content.width == 0 || content.height == 0) return
    val ratio = content.height.toFloat() / content.width
    val heightDp = with(LocalDensity.current) { (MiniWidth.toPx() * ratio).toDp() }.coerceAtMost(160.dp)

    Surface(
        shape = RoundedCornerShape(10.dp),
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
        modifier = modifier,
    ) {
        androidx.compose.foundation.layout.Spacer(
            Modifier
                .size(MiniWidth, heightDp)
                .drawWithCache {
                    val scale = minOf(size.width / content.width, size.height / content.height)
                    val seatSize = Size(metrics.cell * scale, metrics.cell * scale)
                    val available = Path()
                    val booked = Path()
                    val picked = Path()
                    for (seat in seats) {
                        val target = when {
                            seat.name in selected -> picked
                            seat.state == SeatState.Available -> available
                            seat.state == SeatState.Booked -> booked
                            else -> null
                        } ?: continue
                        val topLeft = Offset(metrics.colLeft(seat.col) * scale, metrics.rowTop(seat.row) * scale)
                        target.addRect(androidx.compose.ui.geometry.Rect(topLeft, seatSize))
                    }
                    val stroke = Stroke(1.5.dp.toPx())
                    onDrawBehind {
                        drawPath(available, colors.seatAvailable.copy(alpha = 0.55f))
                        drawPath(booked, colors.seatBooked)
                        drawPath(picked, colors.seatSelected)
                        // Reading the offset here keeps panning a draw-only invalidation.
                        val offset = state.clampedOffset()
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(-offset.x * scale, -offset.y * scale),
                            size = Size(state.viewport.width * scale, state.viewport.height * scale),
                            cornerRadius = CornerRadius(3.dp.toPx()),
                            style = stroke,
                        )
                    }
                },
        )
    }
}
