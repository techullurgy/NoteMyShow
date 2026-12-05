package com.techullurgy.notemyshow.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Brand palette. */
object BrandColors {
    val Ember = Color(0xFFFD5200)
    val EmberLight = Color(0xFFFF8A4C)
    val EmberDeep = Color(0xFFC23E00)
    val Plum = Color(0xFF2A1B3D)
    val Gold = Color(0xFFFFB627)
    val Mint = Color(0xFF1FB57A)
    val Rose = Color(0xFFE5484D)
}

internal val LightColors: ColorScheme = lightColorScheme(
    primary = BrandColors.Ember,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCC),
    onPrimaryContainer = Color(0xFF3A1100),
    secondary = BrandColors.Plum,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE3F7),
    onSecondaryContainer = BrandColors.Plum,
    tertiary = BrandColors.Gold,
    onTertiary = Color(0xFF2B1D00),
    background = Color(0xFFFBF8F6),
    onBackground = Color(0xFF1B1714),
    surface = Color(0xFFFBF8F6),
    onSurface = Color(0xFF1B1714),
    surfaceVariant = Color(0xFFF1EAE5),
    onSurfaceVariant = Color(0xFF5C524C),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F2EF),
    surfaceContainer = Color(0xFFF2ECE8),
    surfaceContainerHigh = Color(0xFFECE5E0),
    surfaceContainerHighest = Color(0xFFE6DED9),
    outline = Color(0xFFB9ADA6),
    outlineVariant = Color(0xFFE2D8D2),
    error = BrandColors.Rose,
    onError = Color.White,
)

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = BrandColors.Ember,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5A1D00),
    onPrimaryContainer = Color(0xFFFFDBCC),
    secondary = Color(0xFFD7C2EE),
    onSecondary = BrandColors.Plum,
    secondaryContainer = Color(0xFF3A2A50),
    onSecondaryContainer = Color(0xFFEDE3F7),
    tertiary = BrandColors.Gold,
    onTertiary = Color(0xFF2B1D00),
    background = Color(0xFF0E0D10),
    onBackground = Color(0xFFEDE6E2),
    surface = Color(0xFF0E0D10),
    onSurface = Color(0xFFEDE6E2),
    surfaceVariant = Color(0xFF2A2528),
    onSurfaceVariant = Color(0xFFBDB2AC),
    surfaceContainerLowest = Color(0xFF09080A),
    surfaceContainerLow = Color(0xFF151317),
    surfaceContainer = Color(0xFF1A171C),
    surfaceContainerHigh = Color(0xFF241F25),
    surfaceContainerHighest = Color(0xFF2E2830),
    outline = Color(0xFF6E6469),
    outlineVariant = Color(0xFF3A3337),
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
    seatBooked = Color(0xFFD9D1CC),
    seatOnSelected = Color.White,
    rating = BrandColors.Gold,
    success = BrandColors.Mint,
    heroScrim = Color(0xFF0E0D10),
)

internal val DarkExtended = NmsExtendedColors(
    seatAvailable = Color(0xFF3DD598),
    seatSelected = BrandColors.Ember,
    seatBooked = Color(0xFF3A3337),
    seatOnSelected = Color.White,
    rating = BrandColors.Gold,
    success = Color(0xFF3DD598),
    heroScrim = Color(0xFF0E0D10),
)
