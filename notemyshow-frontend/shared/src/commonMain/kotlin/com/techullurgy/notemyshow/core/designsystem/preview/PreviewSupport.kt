package com.techullurgy.notemyshow.core.designsystem.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import com.techullurgy.notemyshow.core.designsystem.theme.NoteMyShowTheme
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing

private const val NIGHT = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL
private const val PHONE = "spec:width=411dp,height=891dp"
private const val TABLET = "spec:width=1280dp,height=800dp,dpi=240"

/** A component in the light and the dark theme. */
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = NIGHT)
annotation class ComponentPreviews

/** A whole screen on a phone (light and dark) and on a tablet. */
@Preview(name = "Phone", device = PHONE, showBackground = true)
@Preview(name = "Phone Dark", device = PHONE, showBackground = true, uiMode = NIGHT)
@Preview(name = "Tablet", device = TABLET, showBackground = true)
annotation class ScreenPreviews

/** App theme on a themed surface; the dark variant follows the preview's night mode. */
@Composable
fun PreviewTheme(content: @Composable () -> Unit) {
    NoteMyShowTheme {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}

/** Theme plus a padded column, for showing several states of one component together. */
@Composable
fun ComponentPreview(content: @Composable ColumnScope.() -> Unit) {
    PreviewTheme {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md), content = content)
    }
}
