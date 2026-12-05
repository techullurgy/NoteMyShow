package com.techullurgy.notemyshow.feature.booking.presentation.seats

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.organisms.ActionBar
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.format.Formatters
import com.techullurgy.notemyshow.core.mvi.CollectEvents
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.booking.presentation.seats.map.SeatMap
import com.techullurgy.notemyshow.feature.booking.presentation.seats.map.rememberSeatMapState
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SeatSelectionScreen(
    onBack: () -> Unit,
    onCheckout: (bookingId: String) -> Unit,
    viewModel: SeatSelectionViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEvents(viewModel.events) { event ->
        when (event) {
            is SeatSelectionEvent.OpenCheckout -> onCheckout(event.bookingId)
        }
    }
    SeatSelectionContent(state, viewModel::onAction, onBack)
}

@Composable
internal fun SeatSelectionContent(
    state: SeatSelectionState,
    onAction: (SeatSelectionAction) -> Unit,
    onBack: () -> Unit,
) {
    val show = (state.layout as? Async.Success)?.data?.show
    NmsScreen(
        title = state.movieTitle,
        subtitle = listOfNotNull(
            state.theatreName,
            show?.let { "${Formatters.time(it.startsAt)} · ${it.screenName} · ${it.format}" },
        ).joinToString(" · "),
        onBack = onBack,
        actions = {
            AssistChip(
                onClick = { onAction(SeatSelectionAction.EditQuantity) },
                label = { Text("${state.quantity} ${if (state.quantity == 1) "ticket" else "tickets"}") },
                trailingIcon = { Icon(Icons.Filled.Edit, contentDescription = "Change ticket count") },
                modifier = Modifier.padding(end = Spacing.sm),
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = state.selected.isNotEmpty(),
                enter = slideInVertically { it } + expandVertically(),
                exit = slideOutVertically { it } + shrinkVertically(),
            ) {
                val price = state.price
                ActionBar(
                    title = price?.let { Formatters.money(it.ticketsMinor, it.currency) } ?: "",
                    subtitle = "${state.selected.size}/${state.quantity} · ${state.selected.joinToString()}",
                    actionLabel = if (state.canProceed) "Proceed" else "Pick ${state.quantity - state.selected.size} more",
                    onAction = { onAction(SeatSelectionAction.Proceed) },
                    enabled = state.canProceed,
                    loading = state.submitting,
                )
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            MessageBanner(state.message) { onAction(SeatSelectionAction.MessageShown) }
            when (val layout = state.layout) {
                Async.Loading -> Skeleton(Modifier.fillMaxSize().padding(Spacing.lg))
                is Async.Failure -> ErrorState(layout.error.userMessage(), { onAction(SeatSelectionAction.Retry) }, Modifier.fillMaxSize())
                is Async.Success -> Hall(layout.data, state, onAction, Modifier.weight(1f))
            }
        }
    }

    if (state.askQuantity && state.layout is Async.Success) {
        QuantityPickerSheet(
            initial = state.quantity,
            max = state.maxQuantity,
            onConfirm = { onAction(SeatSelectionAction.QuantityChosen(it)) },
            onDismiss = { onAction(SeatSelectionAction.DismissQuantity) },
        )
    }
}

@Composable
private fun Hall(
    data: ShowSeatLayoutDto,
    state: SeatSelectionState,
    onAction: (SeatSelectionAction) -> Unit,
    modifier: Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        SeatMap(
            rows = data.layout.rows,
            cols = data.layout.cols,
            cells = data.layout.layout,
            sections = data.layout.sections,
            selected = state.selected.toSet(),
            onSeatClick = { onAction(SeatSelectionAction.SeatTapped(it)) },
            state = rememberSeatMapState(data.show.id),
            sectionHeader = { SectionHeader(it, data.show.currency) },
            rowLabel = { RowLabel(it) },
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = Spacing.sm, vertical = Spacing.md),
        )
        ScreenIndicator(Modifier.padding(vertical = Spacing.sm))
        SeatLegend(Modifier.fillMaxWidth().padding(bottom = Spacing.md))
    }
}

@Composable
private fun MessageBanner(message: String?, onShown: () -> Unit) {
    if (message != null) {
        LaunchedEffect(message) {
            delay(4_000)
            onShown()
        }
    }
    AnimatedVisibility(visible = message != null, enter = expandVertically(), exit = shrinkVertically()) {
        Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
            Text(
                message.orEmpty(),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md),
            )
        }
    }
}

