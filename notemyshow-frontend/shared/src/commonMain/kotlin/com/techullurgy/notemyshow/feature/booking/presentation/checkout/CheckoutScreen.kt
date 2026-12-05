package com.techullurgy.notemyshow.feature.booking.presentation.checkout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.backhandler.BackHandler as NavigationBackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.molecules.PriceRow
import com.techullurgy.notemyshow.core.designsystem.organisms.ActionBar
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.format.Formatters
import com.techullurgy.notemyshow.core.mvi.CollectEvents
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.booking.presentation.payment.LocalPaymentLauncher
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CheckoutScreen(
    bookingId: String,
    onBack: () -> Unit,
    onResult: (bookingId: String) -> Unit,
    viewModel: CheckoutViewModel = koinViewModel(key = bookingId) { parametersOf(bookingId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val launcher = LocalPaymentLauncher.current
    val scope = rememberCoroutineScope()
    CollectEvents(viewModel.events) { event ->
        when (event) {
            is CheckoutEvent.LaunchPayment -> scope.launch {
                val outcome = launcher.pay(event.payment, event.amountLabel)
                viewModel.onAction(CheckoutAction.PaymentFinished(outcome))
            }
            is CheckoutEvent.ShowResult -> onResult(event.bookingId)
            CheckoutEvent.Exit -> onBack()
        }
    }
    val leave = { viewModel.onAction(CheckoutAction.Leave) }
    NavigationBackHandler(enabled = true, onBack = leave)
    CheckoutContent(state, viewModel::onAction, leave)
}

@Composable
internal fun CheckoutContent(state: CheckoutState, onAction: (CheckoutAction) -> Unit, onBack: () -> Unit) {
    val booking = (state.booking as? Async.Success)?.data
    NmsScreen(
        title = "Review & pay",
        subtitle = "Seats held for ${formatCountdown(state.secondsLeft)}",
        onBack = onBack,
        bottomBar = {
            if (booking != null) {
                ActionBar(
                    title = Formatters.money(booking.price.totalMinor, booking.price.currency),
                    subtitle = "Total payable",
                    actionLabel = if (state.confirming) "Confirming…" else "Pay now",
                    onAction = { onAction(CheckoutAction.Pay) },
                    enabled = !state.busy && state.secondsLeft > 0,
                    loading = state.busy,
                )
            }
        },
    ) { padding ->
        when (val b = state.booking) {
            Async.Loading -> Skeleton(Modifier.fillMaxSize().padding(padding).padding(Spacing.lg))
            is Async.Failure -> ErrorState(b.error.userMessage(), { onAction(CheckoutAction.Retry) }, Modifier.padding(padding))
            is Async.Success -> Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                    HoldTimer(state.secondsLeft)
                    TicketSummaryCard(state, b.data)
                    PriceCard(b.data)
                    AnimatedVisibility(state.message != null) {
                        Text(state.message.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceCard(booking: BookingDto) {
    val price = booking.price
    androidx.compose.material3.OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text("Payment summary", style = MaterialTheme.typography.titleMedium)
            PriceRow("Tickets (${booking.seats.size})", Formatters.money(price.ticketsMinor, price.currency))
            PriceRow("Convenience fee", Formatters.money(price.convenienceFeeMinor, price.currency))
            PriceRow("GST on fee", Formatters.money(price.taxesMinor, price.currency))
            HorizontalDivider()
            PriceRow("Amount payable", Formatters.money(price.totalMinor, price.currency), emphasized = true)
        }
    }
}

internal fun formatCountdown(seconds: Long): String =
    "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
