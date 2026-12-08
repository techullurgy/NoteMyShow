package com.techullurgy.notemyshow.feature.catalog.presentation.movies

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsChip
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextField
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.molecules.MessageState
import com.techullurgy.notemyshow.core.designsystem.molecules.MovieCard
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityChip
import com.techullurgy.notemyshow.feature.catalog.presentation.common.rememberCityLabel
import org.koin.compose.viewmodel.koinViewModel

private val ChipsConfig = FlexBoxConfig {
    wrap(FlexWrap.Wrap)
    gap(Spacing.sm)
}

@Composable
fun MoviesScreen(
    onMovieClick: (MovieSummaryDto) -> Unit,
    onChangeCity: () -> Unit,
    viewModel: MoviesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MoviesContent(state, viewModel::onAction, onMovieClick, onChangeCity, rememberCityLabel())
}

@Composable
internal fun MoviesContent(
    state: MoviesState,
    onAction: (MoviesAction) -> Unit,
    onMovieClick: (MovieSummaryDto) -> Unit,
    onChangeCity: () -> Unit,
    cityLabel: String,
) {
    NmsScreen(title = "Movies", actions = { CityChip(cityLabel, onChangeCity, Modifier.padding(end = Spacing.sm)) }) { padding ->
        val fullSpan: (androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope.() -> GridItemSpan) = { GridItemSpan(maxLineSpan) }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(156.dp),
            state = rememberLazyGridState(),
            contentPadding = PaddingValues(
                start = Spacing.lg, end = Spacing.lg,
                top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + Spacing.xl,
            ),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "filters", span = fullSpan, contentType = "filters") { Filters(state, onAction) }
            when (val movies = state.movies) {
                Async.Loading -> items(6, contentType = { "skeleton" }) { Skeleton(Modifier.fillMaxWidth().height(260.dp)) }
                is Async.Failure -> item(span = fullSpan) { ErrorState(movies.error.userMessage(), { onAction(MoviesAction.Retry) }) }
                is Async.Success -> if (state.visible.isEmpty()) {
                    item(span = fullSpan) {
                        MessageState("No matches", "Try removing a filter.", actionLabel = "Clear filters", onAction = { onAction(MoviesAction.ClearFilters) })
                    }
                } else {
                    items(state.visible, key = { it.id }, contentType = { "movie" }) { movie ->
                        MovieCard(movie, { onMovieClick(movie) }, Modifier.animateItem())
                    }
                }
            }
        }
    }
}

@Composable
private fun Filters(state: MoviesState, onAction: (MoviesAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md), modifier = Modifier.padding(top = Spacing.sm)) {
        NmsTextField(
            value = state.filter.query,
            onValueChange = { onAction(MoviesAction.Query(it)) },
            label = "Search movies",
            leadingIcon = Icons.Filled.Search,
            modifier = Modifier.fillMaxWidth(),
        )
        FlexBox(config = ChipsConfig) {
            state.options.languages.forEach { lang ->
                NmsChip(lang, lang in state.filter.languages, { onAction(MoviesAction.ToggleLanguage(lang)) })
            }
        }
        FlexBox(config = ChipsConfig) {
            state.options.genres.forEach { genre ->
                NmsChip(genre, genre in state.filter.genres, { onAction(MoviesAction.ToggleGenre(genre)) })
            }
        }
        AnimatedVisibility(state.filter.isActive) {
            NmsTextButton("Clear filters", { onAction(MoviesAction.ClearFilters) })
        }
    }
}
