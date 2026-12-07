package com.techullurgy.notemyshow.core.designsystem.atoms

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.core.designsystem.theme.BrandColors

/**
 * The NoteMyShow logo, drawn from the same geometry as the launcher icons in `brand/`:
 * a white admit-one ticket tilted 12°, with a play button, a tear line and a star.
 */
object NmsLogo {
    /** The ticket with its drop shadow, on a transparent background. Sits on brand-coloured surfaces. */
    val Mark: ImageVector by lazy { logo("NmsLogoMark", MARK_VIEWPORT, background = false) }

    /** The full app icon: the ticket on the brand-coloured square, as on the home screen. */
    val AppIcon: ImageVector by lazy { logo("NmsAppIcon", ICON_VIEWPORT, background = true) }

    private const val ICON_VIEWPORT = 1270.59f
    private const val MARK_VIEWPORT = 760f

    private const val TICKET = "M -280 -200 H 64 A 32 32 0 0 0 128 -200 H 280 A 40 40 0 0 1 320 -160 V 160 " +
        "A 40 40 0 0 1 280 200 H 128 A 32 32 0 0 0 64 200 H -280 A 40 40 0 0 1 -320 160 V -160 " +
        "A 40 40 0 0 1 -280 -200 Z"
    private const val PLAY = "M -160 -76 L -160 76 L -36 0 Z"
    private const val STAR = "M 208 -52 L 220.93 -17.8 L 257.45 -16.07 L 228.92 6.8 L 238.56 42.07 L 208 22 " +
        "L 177.44 42.07 L 187.08 6.8 L 158.55 -16.07 L 195.07 -17.8 Z"

    /** The SVG's dashed tear line (dash 20, gap 22 from y = -150 to 150) as explicit segments. */
    private val TEAR_LINE = listOf(-150f, -108f, -66f, -24f, 18f, 60f, 102f, 144f)
        .map { start -> start to minOf(start + 20f, 150f) }

    private const val TILT = -12f
    private const val SHADOW_DROP = 28f

    private fun logo(name: String, viewport: Float, background: Boolean): ImageVector {
        val size = if (background) 108.dp else 96.dp
        return ImageVector.Builder(name, size, size, viewport, viewport).apply {
            if (background) {
                addPath(addPathNodes("M0 0 H$viewport V$viewport H0 Z"), fill = SolidColor(BrandColors.Ember))
            }
            group(translationX = viewport / 2, translationY = viewport / 2) {
                // Shadow: rotated, then dropped straight down (SVG: translate(0 28) rotate(-12)).
                group(rotate = TILT, translationY = SHADOW_DROP) {
                    addPath(addPathNodes(TICKET), fill = SolidColor(BrandColors.EmberDeep))
                }
                group(rotate = TILT) { ticket() }
            }
        }.build()
    }

    private fun ImageVector.Builder.ticket() {
        val ember = SolidColor(BrandColors.Ember)
        addPath(addPathNodes(TICKET), fill = SolidColor(BrandColors.Paper))
        TEAR_LINE.forEach { (from, to) ->
            addPath(
                addPathNodes("M 96 $from L 96 $to"),
                stroke = ember, strokeLineWidth = 10f, strokeLineCap = StrokeCap.Round,
            )
        }
        addPath(
            addPathNodes(PLAY),
            fill = ember, stroke = ember, strokeLineWidth = 28f, strokeLineJoin = StrokeJoin.Round,
        )
        addPath(
            addPathNodes(STAR),
            fill = ember, stroke = ember, strokeLineWidth = 8f, strokeLineJoin = StrokeJoin.Round,
        )
    }
}

/** The app icon as a rounded tile, e.g. beside the wordmark. */
@Composable
fun NmsAppIconTile(size: Dp, modifier: Modifier = Modifier) {
    Image(
        imageVector = NmsLogo.AppIcon,
        contentDescription = null,
        modifier = modifier.size(size).clip(RoundedCornerShape(size * 0.24f)),
    )
}
