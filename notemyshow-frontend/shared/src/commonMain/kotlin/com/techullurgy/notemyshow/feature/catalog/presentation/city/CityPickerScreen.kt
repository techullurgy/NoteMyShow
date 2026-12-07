package com.techullurgy.notemyshow.feature.catalog.presentation.city

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextField
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.molecules.SectionHeader
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.mvi.CollectEvents
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CityPickerScreen(onDone: () -> Unit, viewModel: CityPickerViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEvents(viewModel.events) { if (it == CityPickerEvent.Done) onDone() }
    CityPickerContent(state, viewModel::onAction, onDone)
}

@Composable
internal fun CityPickerContent(state: CityPickerState, onAction: (CityPickerAction) -> Unit, onDone: () -> Unit) {
    val onAction = onAction
    NmsScreen(title = "Choose your city", onBack = onDone) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            NmsTextField(state.query, { onAction(CityPickerAction.Query(it)) }, "Search city", Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Search)
            when (val cities = state.cities) {
                Async.Loading -> Skeleton(Modifier.fillMaxWidth().padding(vertical = 100.dp))
                is Async.Failure -> ErrorState(cities.error.userMessage(), { onAction(CityPickerAction.Retry) })
                is Async.Success -> {
                    if (state.popular.isNotEmpty()) {
                        SectionHeader("Popular cities")
                        PopularCitiesGrid(state.popular, state.selectedId) { onAction(CityPickerAction.Select(it)) }
                    }
                    if (state.others.isNotEmpty()) {
                        SectionHeader("All cities")
                        state.others.forEach { city ->
                            ListItem(
                                headlineContent = { Text(city.name) },
                                supportingContent = { Text(city.state) },
                                modifier = Modifier.fillMaxWidth().clickable { onAction(CityPickerAction.Select(city)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Experimental Grid: column count follows the available width. */
@Composable
private fun PopularCitiesGrid(cities: List<CityDto>, selectedId: String, onSelect: (CityDto) -> Unit) {
    Grid(
        config = {
            val columns = (constraints.maxWidth.toDp() / 140.dp).toInt().coerceIn(2, 6)
            repeat(columns) { column(1.fr) }
            gap(Spacing.md)
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        cities.forEach { city ->
            val selected = city.id == selectedId
            Surface(
                onClick = { onSelect(city) },
                shape = MaterialTheme.shapes.large,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            ) {
                Box(Modifier.padding(vertical = Spacing.xl, horizontal = Spacing.sm), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(city.name.take(1), style = MaterialTheme.typography.headlineMedium)
                        Text(city.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        }
    }
}
