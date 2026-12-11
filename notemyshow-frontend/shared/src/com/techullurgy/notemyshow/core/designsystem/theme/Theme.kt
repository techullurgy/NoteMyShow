package com.techullurgy.notemyshow.core.designsystem.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LocalExtendedColors = staticCompositionLocalOf { LightExtended }
private val LocalIsDark = staticCompositionLocalOf { false }

object NmsTheme {
    val colors: ColorScheme @Composable get() = MaterialTheme.colorScheme
    val extended: NmsExtendedColors @Composable get() = LocalExtendedColors.current
    val isDark: Boolean @Composable get() = LocalIsDark.current
}

/** App theme with a short cross-fade when switching between light and dark. */
@Composable
fun NoteMyShowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val target = if (darkTheme) DarkColors else LightColors
    val scheme = target.animated()
    CompositionLocalProvider(
        LocalExtendedColors provides if (darkTheme) DarkExtended else LightExtended,
        LocalIsDark provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = rememberNmsTypography(),
            shapes = NmsShapes,
            content = content,
        )
    }
}

@Composable
private fun ColorScheme.animated(): ColorScheme {
    @Composable
    fun Color.anim(): Color = animateColorAsState(this, tween(450), label = "theme").value
    val background by animateColorAsState(background, tween(450), label = "bg")
    return copy(
        background = background,
        surface = surface.anim(),
        onBackground = onBackground.anim(),
        onSurface = onSurface.anim(),
        surfaceVariant = surfaceVariant.anim(),
        onSurfaceVariant = onSurfaceVariant.anim(),
        surfaceContainerLow = surfaceContainerLow.anim(),
        surfaceContainer = surfaceContainer.anim(),
        surfaceContainerHigh = surfaceContainerHigh.anim(),
        surfaceContainerHighest = surfaceContainerHighest.anim(),
    )
}
