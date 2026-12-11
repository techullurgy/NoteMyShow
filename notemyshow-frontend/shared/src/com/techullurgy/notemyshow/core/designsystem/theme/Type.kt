package com.techullurgy.notemyshow.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import org.jetbrains.compose.resources.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.techullurgy.notemyshow.resources.Res
import com.techullurgy.notemyshow.resources.manrope_bold
import com.techullurgy.notemyshow.resources.manrope_extrabold
import com.techullurgy.notemyshow.resources.manrope_medium
import com.techullurgy.notemyshow.resources.manrope_regular
import com.techullurgy.notemyshow.resources.manrope_semibold

/** Manrope (SIL Open Font License, see `licenses/`), in the weights the text styles use. */
@Composable
private fun manropeFamily(): FontFamily {
    val regular = Font(Res.font.manrope_regular, FontWeight.Normal)
    val medium = Font(Res.font.manrope_medium, FontWeight.Medium)
    val semiBold = Font(Res.font.manrope_semibold, FontWeight.SemiBold)
    val bold = Font(Res.font.manrope_bold, FontWeight.Bold)
    val extraBold = Font(Res.font.manrope_extrabold, FontWeight.ExtraBold)
    return remember(regular, medium, semiBold, bold, extraBold) { FontFamily(regular, medium, semiBold, bold, extraBold) }
}

/**
 * Manrope for the reading text (body, label, and so the captions and eyebrows); display, headline and
 * title keep the platform font.
 */
@Composable
internal fun rememberNmsTypography(): Typography {
    val manrope = manropeFamily()
    return remember(manrope) {
        Typography().run {
            copy(
                displaySmall = displaySmall.copy(fontWeight = FontWeight.Black, letterSpacing = (-0.02).em),
                headlineLarge = headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.02).em),
                headlineMedium = headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.015).em),
                headlineSmall = headlineSmall.copy(fontWeight = FontWeight.Bold),
                titleLarge = titleLarge.copy(fontWeight = FontWeight.Bold),
                titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
                titleSmall = titleSmall.copy(fontWeight = FontWeight.SemiBold),
                bodyLarge = bodyLarge.copy(fontFamily = manrope),
                bodyMedium = bodyMedium.copy(fontFamily = manrope),
                bodySmall = bodySmall.copy(fontFamily = manrope),
                labelLarge = labelLarge.copy(fontFamily = manrope, fontWeight = FontWeight.SemiBold, letterSpacing = 0.01.em),
                labelMedium = labelMedium.copy(fontFamily = manrope),
                labelSmall = labelSmall.copy(fontFamily = manrope, fontWeight = FontWeight.SemiBold, letterSpacing = 0.06.em),
            )
        }
    }
}

/** Overline style used for section eyebrows ("NOW SHOWING"): the small label style, bolder and spaced out. */
val Typography.eyebrow: TextStyle
    get() = labelSmall.merge(TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.14.em))
