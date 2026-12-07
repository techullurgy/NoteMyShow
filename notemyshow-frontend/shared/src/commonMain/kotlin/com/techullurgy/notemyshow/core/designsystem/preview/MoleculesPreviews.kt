package com.techullurgy.notemyshow.core.designsystem.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.core.designsystem.molecules.DateChip
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.molecules.MessageState
import com.techullurgy.notemyshow.core.designsystem.molecules.MovieCard
import com.techullurgy.notemyshow.core.designsystem.molecules.OtpInput
import com.techullurgy.notemyshow.core.designsystem.molecules.PriceRow
import com.techullurgy.notemyshow.core.designsystem.molecules.SectionHeader
import com.techullurgy.notemyshow.core.designsystem.molecules.ShowTimeChip
import com.techullurgy.notemyshow.core.designsystem.molecules.TheatreCard
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing

@ComponentPreviews
@Composable
private fun DateChipPreview() = ComponentPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        DateChip(PreviewData.dates[0], selected = true, onClick = {})
        DateChip(PreviewData.dates[1], selected = false, onClick = {})
        DateChip(PreviewData.dates[2], selected = false, onClick = {})
    }
}

@ComponentPreviews
@Composable
private fun MovieCardPreview() = ComponentPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        PreviewData.movies.take(2).forEach { MovieCard(it, {}, Modifier.width(150.dp)) }
    }
}

@ComponentPreviews
@Composable
private fun OtpInputPreview() = ComponentPreview {
    OtpInput(code = "", length = 6, onCodeChange = {})
    OtpInput(code = "4821", length = 6, onCodeChange = {})
    OtpInput(code = "482193", length = 6, onCodeChange = {}, isError = true)
}

@ComponentPreviews
@Composable
private fun PriceRowPreview() = ComponentPreview {
    PriceRow("Tickets (2)", "₹1,700")
    PriceRow("Convenience fee", "₹60")
    PriceRow("Amount payable", "₹1,770.80", emphasized = true)
}

@ComponentPreviews
@Composable
private fun SectionHeaderPreview() = ComponentPreview {
    SectionHeader("Now showing", eyebrow = "In cinemas", actionLabel = "See all")
    SectionHeader("Popular cities")
}

@ComponentPreviews
@Composable
private fun ShowTimeChipPreview() = ComponentPreview {
    // Available, fast filling, almost full and sold out.
    PreviewData.shows().chunked(2).forEach { pair ->
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) { pair.forEach { ShowTimeChip(it, {}) } }
    }
}

@ComponentPreviews
@Composable
private fun StateViewsPreview() = ComponentPreview {
    MessageState("No matches", "Try removing a filter.", actionLabel = "Clear filters")
    ErrorState("You're offline. Check your connection and try again.", {})
}

@ComponentPreviews
@Composable
private fun TheatreCardPreview() = ComponentPreview {
    TheatreCard(PreviewData.theatre.copy(cancellationAvailable = true), {}, Modifier.fillMaxWidth())
    TheatreCard(PreviewData.theatres[1], {}, Modifier.fillMaxWidth(), selected = true)
}
