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
import androidx.compose.ui.tooling.preview.PreviewParameter

// Molecules: one image per state.

internal class DateChipCases : CaseProvider<Sample>(
    "Selected" sample { DateChip(PreviewData.dates[0], selected = true, onClick = {}) },
    "Unselected" sample { DateChip(PreviewData.dates[1], selected = false, onClick = {}) },
    "Row of dates" sample {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            DateChip(PreviewData.dates[0], selected = true, onClick = {})
            DateChip(PreviewData.dates[1], selected = false, onClick = {})
            DateChip(PreviewData.dates[2], selected = false, onClick = {})
        }
    },
)

@ComponentPreviews
@Composable
private fun DateChipPreview(@PreviewParameter(DateChipCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class MovieCardCases : CaseProvider<Sample>(
    "Card" sample { MovieCard(PreviewData.movies[0], {}, Modifier.width(150.dp)) },
    "Card, other movie" sample { MovieCard(PreviewData.movies[1], {}, Modifier.width(150.dp)) },
    "Two in a row" sample {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            PreviewData.movies.take(2).forEach { MovieCard(it, {}, Modifier.width(150.dp)) }
        }
    },
)

@ComponentPreviews
@Composable
private fun MovieCardPreview(@PreviewParameter(MovieCardCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class OtpInputCases : CaseProvider<Sample>(
    "Empty" sample { OtpInput(code = "", length = 6, onCodeChange = {}) },
    "Partly typed" sample { OtpInput(code = "4821", length = 6, onCodeChange = {}) },
    "Complete" sample { OtpInput(code = "482193", length = 6, onCodeChange = {}) },
    "Wrong code" sample { OtpInput(code = "482193", length = 6, onCodeChange = {}, isError = true) },
)

@ComponentPreviews
@Composable
private fun OtpInputPreview(@PreviewParameter(OtpInputCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class PriceRowCases : CaseProvider<Sample>(
    "Line" sample { PriceRow("Tickets (2)", "₹1,700") },
    "Fee" sample { PriceRow("Convenience fee", "₹60") },
    "Total" sample { PriceRow("Amount payable", "₹1,770.80", emphasized = true) },
)

@ComponentPreviews
@Composable
private fun PriceRowPreview(@PreviewParameter(PriceRowCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class SectionHeaderCases : CaseProvider<Sample>(
    "Title only" sample { SectionHeader("Popular cities") },
    "Eyebrow and action" sample { SectionHeader("Now showing", eyebrow = "In cinemas", actionLabel = "See all") },
)

@ComponentPreviews
@Composable
private fun SectionHeaderPreview(@PreviewParameter(SectionHeaderCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

/** One case per availability: available, fast filling, almost full and sold out. */
internal class ShowTimeChipCases : CaseProvider<Sample>(
    *PreviewData.shows().map { show -> show.availability.name.lowercase().replace('_', ' ') sample { ShowTimeChip(show, {}) } }.toTypedArray(),
)

@ComponentPreviews
@Composable
private fun ShowTimeChipPreview(@PreviewParameter(ShowTimeChipCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class StateViewCases : CaseProvider<Sample>(
    "Message with action" sample { MessageState("No matches", "Try removing a filter.", actionLabel = "Clear filters") },
    "Message" sample { MessageState("Nothing here yet", "Check back later.") },
    "Error" sample { ErrorState("You're offline. Check your connection and try again.", {}) },
)

@ComponentPreviews
@Composable
private fun StateViewsPreview(@PreviewParameter(StateViewCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class TheatreCardCases : CaseProvider<Sample>(
    "Cancellable" sample { TheatreCard(PreviewData.theatre.copy(cancellationAvailable = true), {}, Modifier.fillMaxWidth()) },
    "Selected" sample { TheatreCard(PreviewData.theatres[1], {}, Modifier.fillMaxWidth(), selected = true) },
    "Plain" sample { TheatreCard(PreviewData.theatres[1], {}, Modifier.fillMaxWidth()) },
)

@ComponentPreviews
@Composable
private fun TheatreCardPreview(@PreviewParameter(TheatreCardCases::class) case: PreviewCase<Sample>) = ComponentCase(case)
