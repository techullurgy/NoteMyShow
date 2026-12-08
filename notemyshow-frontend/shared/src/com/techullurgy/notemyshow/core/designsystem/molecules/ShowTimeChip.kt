package com.techullurgy.notemyshow.core.designsystem.molecules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.dto.ShowAvailability
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.core.designsystem.theme.NmsTheme
import com.techullurgy.notemyshow.core.format.Formatters

/** Showtime pill colour-coded by availability (green → amber → red → disabled). */
@Composable
fun ShowTimeChip(show: ShowDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val accent = availabilityColor(show.availability)
    val soldOut = show.availability == ShowAvailability.SOLD_OUT
    Surface(
        onClick = onClick,
        enabled = !soldOut,
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = if (soldOut) 0.3f else 0.8f)),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                Formatters.time(show.startsAt),
                style = MaterialTheme.typography.labelLarge,
                color = if (soldOut) MaterialTheme.colorScheme.outline else accent,
            )
            Text(show.format, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun availabilityColor(availability: ShowAvailability): Color = when (availability) {
    ShowAvailability.AVAILABLE -> NmsTheme.extended.success
    ShowAvailability.FAST_FILLING -> NmsTheme.extended.rating
    ShowAvailability.ALMOST_FULL -> MaterialTheme.colorScheme.error
    ShowAvailability.SOLD_OUT -> MaterialTheme.colorScheme.outline
}
