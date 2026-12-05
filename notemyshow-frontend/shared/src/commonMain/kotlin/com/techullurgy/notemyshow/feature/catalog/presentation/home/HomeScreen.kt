package com.techullurgy.notemyshow.feature.catalog.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.designsystem.theme.EyebrowStyle
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.viewmodel.ComponentViewModelHost
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityChip

/**
 * Home is a composition of independent sections; each owns a component-scoped ViewModel, so a
 * section can be added, removed or reused elsewhere without touching a screen-wide ViewModel.
 */
@Composable
fun HomeScreen(
    onMovieClick: (MovieSummaryDto) -> Unit,
    onTheatreClick: (TheatreSummaryDto) -> Unit,
    onSeeAllMovies: () -> Unit,
    onSeeAllTheatres: () -> Unit,
    onChangeCity: () -> Unit,
) {
    ComponentViewModelHost {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).safeDrawingPadding().padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("NOTEMYSHOW", style = EyebrowStyle, color = MaterialTheme.colorScheme.primary)
                    Text("What are we watching?", style = MaterialTheme.typography.headlineSmall)
                }
                CityChip(onChangeCity)
            }
            HeroSection(onMovieClick)
            NowShowingRail(onMovieClick, onSeeAllMovies)
            TheatresRail(onTheatreClick, onSeeAllTheatres)
        }
    }
}
