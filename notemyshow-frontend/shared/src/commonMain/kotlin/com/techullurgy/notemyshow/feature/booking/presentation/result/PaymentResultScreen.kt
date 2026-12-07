package com.techullurgy.notemyshow.feature.booking.presentation.result

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsOutlinedButton
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.theme.NmsTheme
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PaymentResultScreen(
    bookingId: String,
    onDone: () -> Unit,
    onTryAgain: () -> Unit,
    viewModel: PaymentResultViewModel = koinViewModel(key = "result-$bookingId") { parametersOf(bookingId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PaymentResultContent(state, viewModel::onAction, onDone, onTryAgain)
}

@Composable
internal fun PaymentResultContent(
    state: PaymentResultState,
    onAction: (PaymentResultAction) -> Unit,
    onDone: () -> Unit,
    onTryAgain: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()) {
        when (val b = state.booking) {
            Async.Loading -> Skeleton(Modifier.fillMaxSize().padding(Spacing.xl))
            is Async.Failure -> ErrorState(b.error.userMessage(), { onAction(PaymentResultAction.Retry) })
            is Async.Success -> Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.xl, Alignment.CenterVertically),
            ) {
                ResultBadge(state.succeeded)
                Text(
                    if (state.succeeded) "Booking confirmed!" else "Payment failed",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    if (state.succeeded) {
                        "Your tickets are ready. Show this at the entrance."
                    } else {
                        b.data.failureReason ?: "Your seats were released. No money was taken."
                    },
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.succeeded) TicketCard(state, b.data, Modifier.widthIn(max = 420.dp).fillMaxWidth())
                Column(Modifier.widthIn(max = 420.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    if (!state.succeeded) NmsButton("Choose seats again", onTryAgain, Modifier.fillMaxWidth())
                    val doneLabel = if (state.succeeded) "Done" else "Back to home"
                    if (state.succeeded) NmsButton(doneLabel, onDone, Modifier.fillMaxWidth())
                    else NmsOutlinedButton(doneLabel, onDone, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/** Pops in with a spring so success/failure registers instantly. */
@Composable
private fun ResultBadge(success: Boolean) {
    val scale = remember { Animatable(0.4f) }
    LaunchedEffect(success) { scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
    val color = if (success) NmsTheme.extended.success else MaterialTheme.colorScheme.error
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(96.dp)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .background(color, CircleShape),
    ) {
        Icon(if (success) Icons.Filled.Check else Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(52.dp))
    }
}
