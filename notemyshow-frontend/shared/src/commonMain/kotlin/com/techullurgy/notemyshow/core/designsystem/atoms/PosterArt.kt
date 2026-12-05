package com.techullurgy.notemyshow.core.designsystem.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlin.math.abs

/**
 * Artwork that never looks empty: a deterministic duotone gradient (seeded by [title]) is
 * always drawn, and the remote image fades in on top once it loads.
 */
@Composable
fun PosterArt(
    imageUrl: String?,
    title: String,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    showTitle: Boolean = true,
) {
    val brush = remember(title) { posterBrush(title) }
    Box(modifier.clip(shape).background(brush)) {
        if (showTitle) {
            Text(
                text = title.uppercase(),
                color = Color.White.copy(alpha = 0.92f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center).padding(12.dp),
            )
        }
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private val palettes = listOf(
    Color(0xFFFD5200) to Color(0xFF2A1B3D),
    Color(0xFF7B2FF7) to Color(0xFF0E0D10),
    Color(0xFF00A6A6) to Color(0xFF14213D),
    Color(0xFFE5484D) to Color(0xFF3A0CA3),
    Color(0xFFFFB627) to Color(0xFF9D0208),
    Color(0xFF1FB57A) to Color(0xFF0B3C49),
    Color(0xFF4361EE) to Color(0xFF240046),
)

private fun posterBrush(seed: String): Brush {
    val (a, b) = palettes[abs(seed.hashCode()) % palettes.size]
    return Brush.linearGradient(listOf(a, b))
}
