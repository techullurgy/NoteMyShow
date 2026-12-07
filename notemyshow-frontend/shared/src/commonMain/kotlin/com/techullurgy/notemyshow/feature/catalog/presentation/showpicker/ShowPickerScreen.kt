package com.techullurgy.notemyshow.feature.catalog.presentation.showpicker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.common.dto.TheatreShowsDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.molecules.MessageState
import com.techullurgy.notemyshow.core.designsystem.organisms.DateStrip
import com.techullurgy.notemyshow.core.designsystem.organisms.ShowTimesFlow
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.catalog.presentation.common.DatedShowsAction
import com.techullurgy.notemyshow.feature.catalog.presentation.common.DatedShowsState
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ShowPickerScreen(
    movieId: String,
    movieTitle: String,
    onBack: () -> Unit,
    onShowClick: (ShowDto, TheatreSummaryDto) -> Unit,
    viewModel: ShowPickerViewModel = koinViewModel(key = "shows-$movieId") { parametersOf(movieId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ShowPickerContent(movieTitle, state, viewModel::onAction, onBack, onShowClick)
}

@Composable
internal fun ShowPickerContent(
    movieTitle: String,
    state: DatedShowsState<TheatreShowsDto>,
    onAction: (DatedShowsAction) -> Unit,
    onBack: () -> Unit,
    onShowClick: (ShowDto, TheatreSummaryDto) -> Unit,
) {
    val onAction = onAction
    NmsScreen(title = movieTitle, subtitle = "Pick a showtime", onBack = onBack) { padding ->
        val full: androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(360.dp),
            state = rememberLazyGridState(),
            contentPadding = PaddingValues(
                start = Spacing.lg, end = Spacing.lg,
                top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + Spacing.xl,
            ),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "dates", span = full, contentType = "dates") {
                DateStrip(state.dates, state.selectedDate, { onAction(DatedShowsAction.SelectDate(it)) })
            }
            when (val items = state.items) {
                Async.Loading -> items(4, contentType = { "skeleton" }) { Skeleton(Modifier.fillMaxWidth().height(140.dp)) }
                is Async.Failure -> item(span = full) { ErrorState(items.error.userMessage(), { onAction(DatedShowsAction.Retry) }) }
                is Async.Success -> if (items.data.isEmpty()) {
                    item(span = full) { MessageState("No shows", "Nothing is scheduled for this date. Try another day.") }
                } else {
                    items(items.data, key = { it.theatre.id }, contentType = { "theatre" }) { row ->
                        TheatreShowsCard(row, onShowClick, Modifier.animateItem())
                    }
                }
            }
        }
    }
}

@Composable
private fun TheatreShowsCard(row: TheatreShowsDto, onShowClick: (ShowDto, TheatreSummaryDto) -> Unit, modifier: Modifier) {
    OutlinedCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(row.theatre.name, style = MaterialTheme.typography.titleMedium)
            Text(row.theatre.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (row.theatre.cancellationAvailable) {
                Text("Cancellation available", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            }
            ShowTimesFlow(row.shows, { onShowClick(it, row.theatre) })
        }
    }
}
