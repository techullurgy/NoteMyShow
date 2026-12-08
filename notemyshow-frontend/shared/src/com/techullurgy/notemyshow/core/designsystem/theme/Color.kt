package com.techullurgy.notemyshow.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Brand palette, taken from the app icon: the ticket is Paper on Ember, with an EmberDeep shadow.
 * Gold, Mint and Rose are functional colours (ratings, success, errors), not brand accents.
 */
object BrandColors {
    val Ember = Color(0xFFFD5200)
    val EmberLight = Color(0xFFFF8A4C)
    val EmberDeep = Color(0xFFB83B00)
    val Paper = Color(0xFFFFFFFF)
    /** Warm near-black used for dark surfaces and scrims, tinted towards Ember. */
    val Char = Color(0xFF140F0C)
    val Gold = Color(0xFFFFB627)
    val Mint = Color(0xFF1FB57A)
    val Rose = Color(0xFFE5484D)
}

internal val LightColors: ColorScheme = lightColorScheme(
    primary = BrandColors.Ember,
    onPrimary = BrandColors.Paper,
    primaryContainer = Color(0xFFFFDBCC),
    onPrimaryContainer = Color(0xFF3A1100),
    secondary = BrandColors.EmberDeep,
    onSecondary = BrandColors.Paper,
    secondaryContainer = Color(0xFFFBE4D8),
    onSecondaryContainer = Color(0xFF4A1A00),
    tertiary = Color(0xFF8A5A00),
    onTertiary = BrandColors.Paper,
    tertiaryContainer = Color(0xFFFFE0B5),
    onTertiaryContainer = Color(0xFF2B1D00),
    background = Color(0xFFFBF8F6),
    onBackground = Color(0xFF1C1512),
    surface = Color(0xFFFBF8F6),
    onSurface = Color(0xFF1C1512),
    surfaceVariant = Color(0xFFF3EAE5),
    onSurfaceVariant = Color(0xFF5E5049),
    surfaceContainerLowest = BrandColors.Paper,
    surfaceContainerLow = Color(0xFFF8F1ED),
    surfaceContainer = Color(0xFFF3EBE6),
    surfaceContainerHigh = Color(0xFFEDE4DF),
    surfaceContainerHighest = Color(0xFFE7DDD7),
    outline = Color(0xFFBBA9A0),
    outlineVariant = Color(0xFFE4D6CF),
    error = BrandColors.Rose,
    onError = BrandColors.Paper,
)

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = BrandColors.Ember,
    onPrimary = BrandColors.Paper,
    primaryContainer = Color(0xFF5A1D00),
    onPrimaryContainer = Color(0xFFFFDBCC),
    secondary = Color(0xFFFFB596),
    onSecondary = Color(0xFF5A1D00),
    secondaryContainer = Color(0xFF4A2A1C),
    onSecondaryContainer = Color(0xFFFFDBCC),
    tertiary = BrandColors.Gold,
    onTertiary = Color(0xFF2B1D00),
    tertiaryContainer = Color(0xFF4A3300),
    onTertiaryContainer = Color(0xFFFFE0B5),
    background = BrandColors.Char,
    onBackground = Color(0xFFF0E6E1),
    surface = BrandColors.Char,
    onSurface = Color(0xFFF0E6E1),
    surfaceVariant = Color(0xFF2E2622),
    onSurfaceVariant = Color(0xFFC6B6AE),
    surfaceContainerLowest = Color(0xFF0D0A08),
    surfaceContainerLow = Color(0xFF1A1411),
    surfaceContainer = Color(0xFF1F1915),
    surfaceContainerHigh = Color(0xFF2A221E),
    surfaceContainerHighest = Color(0xFF352C28),
    outline = Color(0xFF76665E),
    outlineVariant = Color(0xFF3F3530),
    error = Color(0xFFFF6B6E),
    onError = Color(0xFF3A0006),
)

/** Domain-specific tokens Material doesn't model. */
@Immutable
data class NmsExtendedColors(
    val seatAvailable: Color,
    val seatSelected: Color,
    val seatBooked: Color,
    val seatOnSelected: Color,
    val rating: Color,
    val success: Color,
    val heroScrim: Color,
)

internal val LightExtended = NmsExtendedColors(
    seatAvailable = Color(0xFF1FB57A),
    seatSelected = BrandColors.Ember,
    seatBooked = Color(0xFFDDD1CA),
    seatOnSelected = BrandColors.Paper,
    rating = BrandColors.Gold,
    success = BrandColors.Mint,
    heroScrim = BrandColors.Char,
)

internal val DarkExtended = NmsExtendedColors(
    seatAvailable = Color(0xFF3DD598),
    seatSelected = BrandColors.Ember,
    seatBooked = Color(0xFF3F3530),
    seatOnSelected = BrandColors.Paper,
    rating = BrandColors.Gold,
    success = Color(0xFF3DD598),
    heroScrim = BrandColors.Char,
)
