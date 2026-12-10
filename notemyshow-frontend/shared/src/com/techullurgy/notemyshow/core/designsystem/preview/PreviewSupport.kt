package com.techullurgy.notemyshow.core.designsystem.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.techullurgy.notemyshow.core.designsystem.theme.NoteMyShowTheme
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing

private const val NIGHT = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL

// Window width classes (Material): compact < 600dp, medium 600-839dp, expanded >= 840dp.
private const val COMPACT = "spec:width=411dp,height=891dp,dpi=240"
private const val MEDIUM = "spec:width=700dp,height=1100dp,dpi=240"
private const val EXPANDED = "spec:width=1280dp,height=800dp,dpi=240"
private const val LARGE_TEXT = 1.5f

/**
 * A component, rendered once per state of its [CaseProvider], in the light and the dark theme and
 * with large text. Components are laid out at phone width and wrap their height.
 */
@Preview(name = "Light", widthDp = 411, showBackground = true)
@Preview(name = "Dark", widthDp = 411, showBackground = true, uiMode = NIGHT)
@Preview(name = "Large text", widthDp = 411, showBackground = true, fontScale = LARGE_TEXT)
annotation class ComponentPreviews

/**
 * A whole screen, rendered once per state of its [CaseProvider], in every adaptive case: the
 * compact, medium and expanded window width classes, each in the light and the dark theme, plus
 * large text on a phone.
 */
@Preview(name = "Compact", device = COMPACT, showBackground = true)
@Preview(name = "Compact Dark", device = COMPACT, showBackground = true, uiMode = NIGHT)
@Preview(name = "Compact Large text", device = COMPACT, showBackground = true, fontScale = LARGE_TEXT)
@Preview(name = "Medium", device = MEDIUM, showBackground = true)
@Preview(name = "Medium Dark", device = MEDIUM, showBackground = true, uiMode = NIGHT)
@Preview(name = "Expanded", device = EXPANDED, showBackground = true)
@Preview(name = "Expanded Dark", device = EXPANDED, showBackground = true, uiMode = NIGHT)
annotation class ScreenPreviews

/** One named state of a component or a screen: the name is drawn on the rendered image. */
class PreviewCase<out T>(val name: String, val value: T)

/**
 * Base of every provider: lists the states of one component or screen in the order they are
 * rendered. Subclass it with a no-argument constructor, as `@PreviewParameter` requires.
 */
abstract class CaseProvider<T>(vararg cases: PreviewCase<T>) : PreviewParameterProvider<PreviewCase<T>> {
    private val all = cases.toList()
    override val values: Sequence<PreviewCase<T>> get() = all.asSequence()
    override val count: Int get() = all.size
}

/** `"Loading" named LoginState(loading = true)`. */
infix fun <T> String.named(value: T): PreviewCase<T> = PreviewCase(this, value)

/** What a component provider renders for one state. */
typealias Sample = @Composable () -> Unit

/** `"Disabled" sample { NmsButton(...) }`. */
infix fun String.sample(content: @Composable () -> Unit): PreviewCase<Sample> = PreviewCase(this, content)

/** App theme on a themed surface; the dark variant follows the preview's night mode. */
@Composable
fun PreviewTheme(content: @Composable () -> Unit) {
    NoteMyShowTheme {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}

/**
 * Themed, with the state's [name] on a caption strip above the content, so every image says what it
 * shows. With [fill] the content takes the rest of the window (screens); otherwise it wraps (components).
 */
@Composable
fun CaseFrame(name: String, fill: Boolean, content: @Composable () -> Unit) {
    PreviewTheme {
        Column(Modifier.fillMaxSize()) {
            Text(
                name,
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 8.dp, vertical = 2.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Box(if (fill) Modifier.weight(1f).fillMaxWidth() else Modifier.weight(1f, fill = false), content = { content() })
        }
    }
}

/** A screen in one state: it fills the window under the caption. */
@Composable
fun ScreenCase(case: PreviewCase<*>, content: @Composable () -> Unit) = CaseFrame(case.name, fill = true, content)

/** A component in one state, padded; pass `padded = false` for ones that bleed to the edges. */
@Composable
fun ComponentCase(case: PreviewCase<Sample>, padded: Boolean = true) {
    CaseFrame(case.name, fill = false) {
        if (padded) {
            Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) { case.value() }
        } else {
            case.value()
        }
    }
}
