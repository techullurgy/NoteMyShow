package com.techullurgy.notemyshow.core.designsystem.templates

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsLogo
import com.techullurgy.notemyshow.core.designsystem.theme.BrandColors

/**
 * Size of the ticket on the splash. The iOS launch image (LaunchLogo, 160 pt) and this splash
 * draw the same crop at the same size and position, so the hand-off from the OS is seamless.
 */
val SplashLogoSize: Dp = 160.dp

/** Accessibility label of the splash. Tests also use it to find the splash. */
const val SPLASH_DESCRIPTION = "NoteMyShow is starting"

/**
 * Brand splash: the ticket logo exactly centred on Ember, with the wordmark rising in beneath it.
 * Ember in both light and dark theme, like the Android system splash and the app icon.
 */
@Composable
fun NmsSplashScreen(modifier: Modifier = Modifier, logoSize: Dp = SplashLogoSize) {
    // Previews show the settled frame; at runtime the wordmark animates in.
    val reveal = remember { Animatable(0f) }
    val inspection = LocalInspectionMode.current
    LaunchedEffect(inspection) {
        if (inspection) reveal.snapTo(1f) else reveal.animateTo(1f, tween(durationMillis = 600, delayMillis = 150, easing = FastOutSlowInEasing))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BrandColors.Ember)
            .semantics { contentDescription = SPLASH_DESCRIPTION },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Equal weights above and below keep the logo at the exact centre, whatever the wordmark needs.
        Spacer(Modifier.weight(1f))
        Image(NmsLogo.Mark, contentDescription = null, modifier = Modifier.size(logoSize))
        Wordmark(
            modifier = Modifier.weight(1f).graphicsLayer {
                alpha = reveal.value
                translationY = (1f - reveal.value) * 16.dp.toPx()
            },
        )
    }
}

@Composable
private fun ColumnScope.Wordmark(modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Spacer(Modifier.height(16.dp))
        Text("NoteMyShow", style = MaterialTheme.typography.headlineLarge, color = BrandColors.Paper)
        Text(
            "Movies · Shows · Tickets",
            style = MaterialTheme.typography.labelLarge,
            color = BrandColors.Paper.copy(alpha = 0.8f),
        )
    }
}
