package com.techullurgy.notemyshow.feature.booking.presentation.seats.map

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.core.designsystem.theme.NmsTheme

/** Seats are slightly rounded at the back-rest (top) like a cinema chair. */
internal val SeatShape = RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp, bottomStart = 4.dp, bottomEnd = 4.dp)

@Composable
internal fun SeatCell(
    seat: SeatLayoutCell.Seat,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NmsTheme.extended
    val available = seat.state == SeatState.Available
    val fill by animateColorAsState(
        when {
            selected -> colors.seatSelected
            seat.state == SeatState.Booked -> colors.seatBooked
            else -> Color.Transparent
        },
        label = "seatFill",
    )
    val scale by animateFloatAsState(
        if (selected) 1.08f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "seatScale",
    )
    val outline = if (available && !selected) colors.seatAvailable else Color.Transparent
    val number = seat.name.drop(1)
    val stateLabel = when {
        selected -> "selected"
        available -> "available"
        seat.state == SeatState.Booked -> "sold"
        else -> "not available"
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                rotationZ = seat.rotationDegrees.toFloat()
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                drawRoundRectFill(fill)
                if (seat.state == SeatState.NotAvailable) drawUnavailableMark(colors.seatBooked)
            }
            .border(1.dp, outline, SeatShape)
            .semantics {
                contentDescription = "Seat ${seat.name}, $stateLabel"
                this.selected = selected
            }
            .then(if (available) Modifier.clickable(role = Role.Checkbox, onClick = onClick) else Modifier),
    ) {
        if (seat.state != SeatState.NotAvailable) {
            Text(
                text = number,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    selected -> colors.seatOnSelected
                    available -> colors.seatAvailable
                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                },
                maxLines = 1,
            )
        }
    }
}

private fun DrawScope.drawRoundRectFill(color: Color) {
    if (color.alpha == 0f) return
    drawOutline(SeatShape.createOutline(size, layoutDirection, this), color)
}

private fun DrawScope.drawUnavailableMark(color: Color) {
    val inset = size.minDimension * 0.3f
    val stroke = 1.5.dp.toPx()
    val c = color.copy(alpha = 0.5f)
    drawLine(c, Offset(inset, inset), Offset(size.width - inset, size.height - inset), stroke)
    drawLine(c, Offset(size.width - inset, inset), Offset(inset, size.height - inset), stroke)
}
