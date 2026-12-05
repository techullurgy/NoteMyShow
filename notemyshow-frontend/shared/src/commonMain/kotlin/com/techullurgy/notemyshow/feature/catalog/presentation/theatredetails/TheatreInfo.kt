package com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.core.designsystem.atoms.Tag
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing

private val TagsConfig = FlexBoxConfig {
    wrap(FlexWrap.Wrap)
    gap(Spacing.xs)
}

@Composable
internal fun TheatreInfo(details: TheatreDetailsDto) {
    Column(Modifier.padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        FlexBox(config = TagsConfig) {
            details.theatre.amenities.forEach { Tag(it) }
            if (details.theatre.cancellationAvailable) Tag("Cancellation", color = MaterialTheme.colorScheme.tertiaryContainer)
        }
        Text(
            details.screens.joinToString(" · ") { "${it.name} (${it.format})" },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
