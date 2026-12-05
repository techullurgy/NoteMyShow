package com.techullurgy.notemyshow.feature.booking.presentation.result

import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.format.Formatters

/** Ticket stub with a perforation line and a deterministic entry code pattern. */
@Composable
internal fun TicketCard(state: PaymentResultState, booking: BookingDto, modifier: Modifier = Modifier) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = modifier) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(state.movieTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(state.theatreName, color = MaterialTheme.colorScheme.onSurfaceVariant)
            state.show?.let { Text("${Formatters.time(it.startsAt)} · ${it.screenName} · ${it.format}") }
            Text("Seats ${SeatLayoutRules.displayLabel(booking.seats)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        Perforation()
        Row(
            Modifier.fillMaxWidth().padding(Spacing.lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text("BOOKING ID", style = MaterialTheme.typography.labelSmall)
                Text(booking.id, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.titleMedium)
                Text(
                    Formatters.money(booking.price.totalMinor, booking.price.currency) + " paid",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            EntryCode(booking.id, Modifier.size(88.dp))
        }
    }
}

@Composable
private fun Perforation() {
    val color = MaterialTheme.colorScheme.outlineVariant
    Spacer(
        Modifier.fillMaxWidth().padding(horizontal = Spacing.md).size(height = 1.dp, width = 0.dp).drawWithCache {
            val effect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
            onDrawBehind { drawLine(color, Offset.Zero, Offset(size.width, 0f), 1.5.dp.toPx(), pathEffect = effect) }
        },
    )
}

/** Not a real QR code: a stable 9x9 pattern derived from the booking id, for the look. */
@Composable
private fun EntryCode(seed: String, modifier: Modifier) {
    val ink = MaterialTheme.colorScheme.onSurface
    Spacer(
        modifier.aspectRatio(1f).drawWithCache {
            val n = 9
            val cell = size.width / n
            var bits = seed.fold(1125899906842597L) { h, c -> 31 * h + c.code }
            val on = BooleanArray(n * n) { i ->
                bits = bits xor (bits shl 13) xor (bits ushr 7) xor (bits shl 17)
                val r = i / n
                val c = i % n
                val finder = (r < 3 && c < 3) || (r < 3 && c >= n - 3) || (r >= n - 3 && c < 3)
                finder || (bits and 1L) == 1L
            }
            onDrawBehind {
                for (i in on.indices) if (on[i]) {
                    drawRect(ink, Offset((i % n) * cell, (i / n) * cell), Size(cell * 0.9f, cell * 0.9f))
                }
            }
        },
    )
}
