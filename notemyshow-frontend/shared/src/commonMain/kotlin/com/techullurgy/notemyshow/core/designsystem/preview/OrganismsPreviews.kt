package com.techullurgy.notemyshow.core.designsystem.preview

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.techullurgy.notemyshow.core.designsystem.organisms.ActionBar
import com.techullurgy.notemyshow.core.designsystem.organisms.DateStrip
import com.techullurgy.notemyshow.core.designsystem.organisms.HeroCarousel
import com.techullurgy.notemyshow.core.designsystem.organisms.ShowTimesFlow
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen

@ComponentPreviews
@Composable
private fun ActionBarPreview() = ComponentPreview {
    ActionBar("₹1,700", "2/2 · C5, C6", "Proceed", {})
    ActionBar("₹850", "1/2 · C5", "Pick 1 more", {}, enabled = false)
    ActionBar("₹1,770.80", "Total payable", "Pay now", {}, loading = true)
}

@ComponentPreviews
@Composable
private fun DateStripPreview() = ComponentPreview {
    DateStrip(PreviewData.dates, PreviewData.dates[1], {})
}

@ComponentPreviews
@Composable
private fun HeroCarouselPreview() = PreviewTheme {
    HeroCarousel(PreviewData.movies.take(5), {})
}

@ComponentPreviews
@Composable
private fun ShowTimesFlowPreview() = ComponentPreview {
    ShowTimesFlow(PreviewData.shows() + PreviewData.shows(movie = PreviewData.movies[1]), {})
}

@ScreenPreviews
@Composable
private fun NmsScreenPreview() = PreviewTheme {
    NmsScreen(title = PreviewData.movie.title, subtitle = PreviewData.theatre.name, onBack = {}) { padding ->
        Text("Screen content", Modifier.fillMaxSize().padding(padding))
    }
}
