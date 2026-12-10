package com.techullurgy.notemyshow.core.designsystem.preview

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.core.designsystem.organisms.ActionBar
import com.techullurgy.notemyshow.core.designsystem.organisms.DateStrip
import com.techullurgy.notemyshow.core.designsystem.organisms.HeroCarousel
import com.techullurgy.notemyshow.core.designsystem.organisms.ShowTimesFlow
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen
import com.techullurgy.notemyshow.core.designsystem.templates.NmsSplashScreen
import androidx.compose.ui.tooling.preview.PreviewParameter

// Organisms and templates: one image per state.

internal class ActionBarCases : CaseProvider<Sample>(
    "Ready" sample { ActionBar("₹1,700", "2/2 · C5, C6", "Proceed", {}) },
    "Disabled" sample { ActionBar("₹850", "1/2 · C5", "Pick 1 more", {}, enabled = false) },
    "Loading" sample { ActionBar("₹1,770.80", "Total payable", "Pay now", {}, loading = true) },
)

@ComponentPreviews
@Composable
private fun ActionBarPreview(@PreviewParameter(ActionBarCases::class) case: PreviewCase<Sample>) = ComponentCase(case, padded = false)

internal class DateStripCases : CaseProvider<Sample>(
    "First day selected" sample { DateStrip(PreviewData.dates, PreviewData.dates[0], {}) },
    "Second day selected" sample { DateStrip(PreviewData.dates, PreviewData.dates[1], {}) },
    "Last day selected" sample { DateStrip(PreviewData.dates, PreviewData.dates.last(), {}) },
)

@ComponentPreviews
@Composable
private fun DateStripPreview(@PreviewParameter(DateStripCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class HeroCarouselCases : CaseProvider<Sample>(
    "Five movies" sample { HeroCarousel(PreviewData.movies.take(5), {}) },
    "One movie" sample { HeroCarousel(PreviewData.movies.take(1), {}) },
)

@ComponentPreviews
@Composable
private fun HeroCarouselPreview(@PreviewParameter(HeroCarouselCases::class) case: PreviewCase<Sample>) = ComponentCase(case, padded = false)

internal class ShowTimesFlowCases : CaseProvider<Sample>(
    "Four shows" sample { ShowTimesFlow(PreviewData.shows(), {}) },
    "Eight shows" sample { ShowTimesFlow(PreviewData.shows() + PreviewData.shows(movie = PreviewData.movies[1]), {}) },
    "One show" sample { ShowTimesFlow(PreviewData.shows().take(1), {}) },
)

@ComponentPreviews
@Composable
private fun ShowTimesFlowPreview(@PreviewParameter(ShowTimesFlowCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class TemplateCases : CaseProvider<Sample>(
    "NmsScreen" sample {
        NmsScreen(title = PreviewData.movie.title, subtitle = PreviewData.theatre.name, onBack = {}) { padding ->
            Text("Screen content", Modifier.fillMaxSize().padding(padding))
        }
    },
    "NmsScreen, no subtitle" sample {
        NmsScreen(title = PreviewData.movie.title, onBack = {}) { padding -> Text("Screen content", Modifier.fillMaxSize().padding(padding)) }
    },
    // The iOS / desktop splash is Ember in both themes, like the Android system splash.
    "Splash" sample { NmsSplashScreen() },
)

@ScreenPreviews
@Composable
private fun TemplatesPreview(@PreviewParameter(TemplateCases::class) case: PreviewCase<Sample>) = ScreenCase(case) { case.value() }

/** The desktop splash window has its own size, so it is one fixed preview. */
@Preview(name = "Desktop splash window", widthDp = 480, heightDp = 320)
@Composable
private fun DesktopSplashPreview() = PreviewTheme { NmsSplashScreen(logoSize = 128.dp) }
