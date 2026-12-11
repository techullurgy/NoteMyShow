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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.core.designsystem.theme.eyebrow
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsAppIconTile
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.viewmodel.componentViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityChip
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityListAction
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityTheatresViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.common.NowShowingViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.common.rememberCityLabel

/**
 * Home is a composition of independent sections. Each data source is a component-scoped ViewModel
 * (from the entry's component store), so a section can be added, removed or reused elsewhere
 * without a screen-wide ViewModel; the sections themselves are stateless.
 */
@Composable
fun HomeScreen(
    onMovieClick: (MovieSummaryDto) -> Unit,
    onTheatreClick: (TheatreSummaryDto) -> Unit,
    onSeeAllMovies: () -> Unit,
    onSeeAllTheatres: () -> Unit,
    onChangeCity: () -> Unit,
) {
    val nowShowing = componentViewModel<NowShowingViewModel>("now-showing")
    val theatres = componentViewModel<CityTheatresViewModel>("city-theatres")
    val movies by nowShowing.state.collectAsStateWithLifecycle()
    val cinemas by theatres.state.collectAsStateWithLifecycle()
    HomeContent(
        movies = movies.items,
        theatres = cinemas.items,
        cityLabel = rememberCityLabel(),
        onRetryMovies = { nowShowing.onAction(CityListAction.Retry) },
        onRetryTheatres = { theatres.onAction(CityListAction.Retry) },
        onMovieClick = onMovieClick,
        onTheatreClick = onTheatreClick,
        onSeeAllMovies = onSeeAllMovies,
        onSeeAllTheatres = onSeeAllTheatres,
        onChangeCity = onChangeCity,
    )
}

@Composable
internal fun HomeContent(
    movies: Async<List<MovieSummaryDto>>,
    theatres: Async<List<TheatreSummaryDto>>,
    cityLabel: String,
    onRetryMovies: () -> Unit,
    onRetryTheatres: () -> Unit,
    onMovieClick: (MovieSummaryDto) -> Unit,
    onTheatreClick: (TheatreSummaryDto) -> Unit,
    onSeeAllMovies: () -> Unit,
    onSeeAllTheatres: () -> Unit,
    onChangeCity: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).safeDrawingPadding().padding(bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            NmsAppIconTile(40.dp)
            Column(Modifier.weight(1f)) {
                Text("NOTEMYSHOW", style = MaterialTheme.typography.eyebrow, color = MaterialTheme.colorScheme.primary)
                Text("What are we watching?", style = MaterialTheme.typography.headlineSmall)
            }
            CityChip(cityLabel, onChangeCity)
        }
        HeroSection(movies, onMovieClick)
        NowShowingRail(movies, onRetryMovies, onMovieClick, onSeeAllMovies)
        TheatresRail(theatres, onRetryTheatres, onTheatreClick, onSeeAllTheatres)
    }
}
