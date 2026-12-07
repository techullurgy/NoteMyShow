package com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.organisms.ActionBar
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MovieDetailsScreen(
    movieId: String,
    onBack: (() -> Unit)?,
    onBook: (MovieDetailsDto) -> Unit,
    viewModel: MovieDetailsViewModel = koinViewModel(key = "movie-$movieId") { parametersOf(movieId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MovieDetailsContent(state, viewModel::onAction, onBack, onBook)
}

@Composable
internal fun MovieDetailsContent(
    state: MovieDetailsState,
    onAction: (MovieDetailsAction) -> Unit,
    onBack: (() -> Unit)?,
    onBook: (MovieDetailsDto) -> Unit,
) {
    val movie = (state.movie as? Async.Success)?.data
    NmsScreen(
        title = movie?.summary?.title ?: "",
        onBack = onBack,
        bottomBar = {
            if (movie != null) {
                ActionBar(
                    title = movie.summary.title,
                    subtitle = movie.summary.languages.joinToString(),
                    actionLabel = "Book tickets",
                    onAction = { onBook(movie) },
                )
            }
        },
    ) { padding ->
        when (val m = state.movie) {
            Async.Loading -> Skeleton(Modifier.fillMaxSize().padding(padding).padding(Spacing.lg))
            is Async.Failure -> ErrorState(m.error.userMessage(), { onAction(MovieDetailsAction.Retry) }, Modifier.padding(padding))
            is Async.Success -> Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 920.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                    MovieHeader(m.data.summary)
                    MovieTabs(m.data, state.tab) { onAction(MovieDetailsAction.SelectTab(it)) }
                }
            }
        }
    }
}

/**
 * Each tab's UI state (e.g. nested scroll positions) is kept in a SaveableStateHolder, so switching
 * tabs back and forth restores exactly where the user left off.
 */
@Composable
private fun MovieTabs(movie: MovieDetailsDto, selected: MovieTab, onSelect: (MovieTab) -> Unit) {
    val holder = rememberSaveableStateHolder()
    Column {
        PrimaryTabRow(selectedTabIndex = selected.ordinal) {
            MovieTab.entries.forEach { tab ->
                Tab(selected = tab == selected, onClick = { onSelect(tab) }, text = { Text(tab.title) })
            }
        }
        AnimatedContent(selected, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "movieTab") { tab ->
            holder.SaveableStateProvider(tab.name) {
                when (tab) {
                    MovieTab.About -> AboutTab(movie)
                    MovieTab.Cast -> CastTab(movie)
                }
            }
        }
    }
}
