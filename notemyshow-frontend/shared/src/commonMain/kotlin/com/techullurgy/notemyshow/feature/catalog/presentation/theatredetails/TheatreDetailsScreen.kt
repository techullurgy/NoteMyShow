package com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.MovieShowsDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.designsystem.atoms.PosterArt
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.molecules.MessageState
import com.techullurgy.notemyshow.core.designsystem.organisms.DateStrip
import com.techullurgy.notemyshow.core.designsystem.organisms.ShowTimesFlow
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.dataOrNull
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.core.viewmodel.componentViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.common.DatedShowsAction
import com.techullurgy.notemyshow.feature.catalog.presentation.common.DatedShowsState
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import org.koin.core.parameter.parametersOf

/** Detail pane of the theatres list-detail scene. [onBack] is null when shown beside the list. */
@Composable
fun TheatreDetailsScreen(
    theatreId: String,
    onBack: (() -> Unit)?,
    onShowClick: (ShowDto, MovieSummaryDto, TheatreSummaryDto) -> Unit,
) {
    val info = componentViewModel<TheatreInfoViewModel>("info-$theatreId") { parametersOf(theatreId) }
    val showsVm = componentViewModel<TheatreShowsViewModel>("shows-$theatreId") { parametersOf(theatreId) }
    val details by info.state.collectAsStateWithLifecycle()
    val shows by showsVm.state.collectAsStateWithLifecycle()
    TheatreDetailsContent(details, shows, info::retry, showsVm::onAction, onBack, onShowClick)
}

@Composable
internal fun TheatreDetailsContent(
    details: Async<TheatreDetailsDto>,
    shows: DatedShowsState<MovieShowsDto>,
    onRetryInfo: () -> Unit,
    onShowsAction: (DatedShowsAction) -> Unit,
    onBack: (() -> Unit)?,
    onShowClick: (ShowDto, MovieSummaryDto, TheatreSummaryDto) -> Unit,
) {
    val theatre = details.dataOrNull?.theatre

    NmsScreen(title = theatre?.name ?: "Cinema", subtitle = theatre?.address, onBack = onBack) { padding ->
        LazyColumn(
            state = rememberLazyListState(),
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "info", contentType = "info") {
                when (val d = details) {
                    Async.Loading -> Skeleton(Modifier.fillMaxWidth().height(80.dp).padding(horizontal = Spacing.lg))
                    is Async.Failure -> ErrorState(d.error.userMessage(), onRetryInfo)
                    is Async.Success -> TheatreInfo(d.data)
                }
            }
            item(key = "dates", contentType = "dates") {
                DateStrip(shows.dates, shows.selectedDate, { onShowsAction(DatedShowsAction.SelectDate(it)) })
            }
            movieRows(shows.items, onRetry = { onShowsAction(DatedShowsAction.Retry) }) { show, movie ->
                theatre?.let { onShowClick(show, movie, it) }
            }
        }
    }
}

private fun LazyListScope.movieRows(
    items: Async<List<MovieShowsDto>>,
    onRetry: () -> Unit,
    onShowClick: (ShowDto, MovieSummaryDto) -> Unit,
) {
    when (items) {
        Async.Loading -> items(3, contentType = { "skeleton" }) { Skeleton(Modifier.fillMaxWidth().height(120.dp).padding(horizontal = Spacing.lg)) }
        is Async.Failure -> item { ErrorState(items.error.userMessage(), onRetry) }
        is Async.Success -> {
            if (items.data.isEmpty()) item { MessageState("No shows", "Nothing is scheduled here for this date.") }
            items(items.data, key = { it.movie.id }, contentType = { "movie-shows" }) { row ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = Spacing.lg).animateItem(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    PosterArt(row.movie.posterUrl, row.movie.title, Modifier.width(72.dp).aspectRatio(2f / 3f), showTitle = false)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Text(row.movie.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${row.movie.certificate} · ${row.movie.languages.joinToString()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ShowTimesFlow(row.shows, { onShowClick(it, row.movie) })
                    }
                }
            }
        }
    }
}
