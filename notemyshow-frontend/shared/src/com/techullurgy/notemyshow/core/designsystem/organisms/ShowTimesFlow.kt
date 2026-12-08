package com.techullurgy.notemyshow.core.designsystem.organisms

import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.core.designsystem.molecules.ShowTimeChip
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing

private val ShowTimesConfig = FlexBoxConfig {
    wrap(FlexWrap.Wrap)
    gap(Spacing.sm)
}

/** Wrapping showtime pills; FlexBox reflows naturally from phone to desktop widths. */
@Composable
fun ShowTimesFlow(shows: List<ShowDto>, onShowClick: (ShowDto) -> Unit, modifier: Modifier = Modifier) {
    FlexBox(modifier = modifier, config = ShowTimesConfig) {
        shows.forEach { show -> ShowTimeChip(show = show, onClick = { onShowClick(show) }) }
    }
}
