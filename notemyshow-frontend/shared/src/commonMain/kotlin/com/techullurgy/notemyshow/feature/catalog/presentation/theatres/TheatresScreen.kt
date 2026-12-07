package com.techullurgy.notemyshow.feature.catalog.presentation.theatres

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextField
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.molecules.MessageState
import com.techullurgy.notemyshow.core.designsystem.molecules.TheatreCard
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityChip
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityListState
import com.techullurgy.notemyshow.feature.catalog.presentation.common.rememberCityLabel
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityListAction
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityTheatresViewModel
import org.koin.compose.viewmodel.koinViewModel

/** List pane of the theatres list-detail scene. */
@Composable
fun TheatresScreen(
    selectedTheatreId: String?,
    onTheatreClick: (TheatreSummaryDto) -> Unit,
    onChangeCity: () -> Unit,
    viewModel: CityTheatresViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TheatresContent(state, { viewModel.onAction(CityListAction.Retry) }, selectedTheatreId, onTheatreClick, onChangeCity, rememberCityLabel())
}

@Composable
internal fun TheatresContent(
    state: CityListState<TheatreSummaryDto>,
    onRetry: () -> Unit,
    selectedTheatreId: String?,
    onTheatreClick: (TheatreSummaryDto) -> Unit,
    onChangeCity: () -> Unit,
    cityLabel: String,
) {
    var query by rememberSaveable { mutableStateOf("") }
    NmsScreen(title = "Cinemas", actions = { CityChip(cityLabel, onChangeCity, Modifier.padding(end = Spacing.sm)) }) { padding ->
        LazyColumn(
            state = rememberLazyListState(),
            contentPadding = PaddingValues(
                start = Spacing.lg, end = Spacing.lg,
                top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + Spacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "search", contentType = "search") {
                NmsTextField(query, { query = it }, "Search cinemas", Modifier.fillMaxWidth().padding(top = Spacing.sm), leadingIcon = Icons.Filled.Search)
            }
            when (val items = state.items) {
                Async.Loading -> items(5, contentType = { "skeleton" }) { Skeleton(Modifier.fillMaxWidth().height(96.dp)) }
                is Async.Failure -> item { ErrorState(items.error.userMessage(), { onRetry() }) }
                is Async.Success -> {
                    val visible = items.data.filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }
                    if (visible.isEmpty()) item { MessageState("No cinemas", "Nothing matches \"$query\".") }
                    items(visible, key = { it.id }, contentType = { "theatre" }) { theatre ->
                        TheatreCard(
                            theatre = theatre,
                            onClick = { onTheatreClick(theatre) },
                            selected = theatre.id == selectedTheatreId,
                            modifier = Modifier.fillMaxWidth().animateItem(),
                        )
                    }
                }
            }
        }
    }
}
