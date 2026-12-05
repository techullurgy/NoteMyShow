package com.techullurgy.notemyshow.feature.booking.presentation.seats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.core.SeatSection
import com.techullurgy.notemyshow.core.designsystem.theme.NmsTheme
import com.techullurgy.notemyshow.core.format.Formatters

/** Pinned row letter; its background hides seats sliding underneath while panning. */
@Composable
internal fun RowLabel(label: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun SectionHeader(section: SeatSection, currency: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            section.name.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            Formatters.money(section.priceMinor, currency),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/** Curved screen glow at the bottom of the hall: "all eyes this way". */
@Composable
internal fun ScreenIndicator(modifier: Modifier = Modifier) {
    val glow = MaterialTheme.colorScheme.primary
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(
            Modifier
                .fillMaxWidth(0.72f)
                .height(28.dp)
                .drawWithCache {
                    val arc = Path().apply {
                        moveTo(0f, size.height * 0.15f)
                        quadraticTo(size.width / 2, size.height * 0.95f, size.width, size.height * 0.15f)
                    }
                    val beam = Path().apply {
                        addPath(arc)
                        lineTo(size.width * 0.9f, 0f)
                        lineTo(size.width * 0.1f, 0f)
                        close()
                    }
                    val beamBrush = Brush.verticalGradient(listOf(Color.Transparent, glow.copy(alpha = 0.18f)))
                    val stroke = Stroke(3.dp.toPx())
                    onDrawBehind {
                        drawPath(beam, beamBrush)
                        drawPath(arc, glow, style = stroke)
                    }
                },
        )
        Text(
            "All eyes this way please",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
internal fun SeatLegend(modifier: Modifier = Modifier) {
    val c = NmsTheme.extended
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)) {
        LegendItem("Available", Modifier.border(1.dp, c.seatAvailable, RoundedCornerShape(4.dp)))
        LegendItem("Selected", Modifier.background(c.seatSelected, RoundedCornerShape(4.dp)))
        LegendItem("Sold", Modifier.background(c.seatBooked, RoundedCornerShape(4.dp)))
    }
}

@Composable
private fun LegendItem(label: String, swatch: Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(swatch.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

