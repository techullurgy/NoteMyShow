package com.techullurgy.notemyshow.feature.booking.presentation.checkout

import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.core.designsystem.atoms.PosterArt
import com.techullurgy.notemyshow.core.designsystem.atoms.Tag
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.format.Formatters

private const val HOLD_SECONDS = 8 * 60f

@Composable
internal fun HoldTimer(secondsLeft: Long) {
    val urgent = secondsLeft in 1..60
    val color by animateColorAsState(if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, label = "hold")
    val progress by animateFloatAsState((secondsLeft / HOLD_SECONDS).coerceIn(0f, 1f), label = "holdProgress")
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Complete payment in", style = MaterialTheme.typography.bodyMedium)
            Text(formatCountdown(secondsLeft), color = color, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(progress = { progress }, color = color, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
internal fun TicketSummaryCard(state: CheckoutState, booking: BookingDto) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(Spacing.lg), horizontalArrangement = Arrangement.spacedBy(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            PosterArt(imageUrl = null, title = state.movieTitle, showTitle = false, modifier = Modifier.size(64.dp, 92.dp))
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs), modifier = Modifier.weight(1f)) {
                Text(state.movieTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(state.theatreName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                state.show?.let { show ->
                    Text(
                        "${Formatters.time(show.startsAt)} · ${show.screenName}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Tag(show.format)
                        Tag(show.language)
                    }
                }
                Text(
                    "Seats: ${SeatLayoutRules.displayLabel(booking.seats)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
