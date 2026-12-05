package com.techullurgy.notemyshow.feature.auth.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsIcons
import com.techullurgy.notemyshow.core.designsystem.theme.BrandColors
import com.techullurgy.notemyshow.core.designsystem.theme.EyebrowStyle
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing

/**
 * Auth page template. Compact: single scrolling column. Expanded (≥ 840dp): brand panel + form side by side.
 */
@Composable
fun AuthTemplate(
    eyebrow: String,
    title: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val wide = currentWindowAdaptiveInfo().windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    Row(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (wide) BrandPanel(Modifier.weight(1f).fillMaxHeight())
        Box(Modifier.weight(1f).fillMaxHeight().safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 460.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                } else if (!wide) {
                    BrandMark()
                }
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(eyebrow.uppercase(), style = EyebrowStyle, color = MaterialTheme.colorScheme.primary)
                    Text(title, style = MaterialTheme.typography.headlineMedium)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                content()
            }
        }
    }
}

@Composable
private fun BrandPanel(modifier: Modifier) {
    Box(
        modifier.background(Brush.linearGradient(listOf(BrandColors.Ember, BrandColors.EmberDeep, BrandColors.Plum))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Icon(NmsIcons.Ticket, null, Modifier.size(96.dp), tint = Color.White)
            Text("NoteMyShow", style = MaterialTheme.typography.displaySmall, color = Color.White)
            Text("Every seat has a story.", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun BrandMark(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Box(
            Modifier.size(40.dp).background(Brush.linearGradient(listOf(BrandColors.Ember, BrandColors.EmberDeep)), MaterialTheme.shapes.medium),
            contentAlignment = Alignment.Center,
        ) { Icon(NmsIcons.Ticket, null, Modifier.size(24.dp), tint = Color.White) }
        Text("NoteMyShow", style = MaterialTheme.typography.titleLarge)
    }
}
