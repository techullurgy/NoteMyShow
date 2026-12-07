package com.techullurgy.notemyshow.feature.booking.presentation.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsOutlinedButton
import com.techullurgy.notemyshow.core.designsystem.atoms.Tag
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.booking.domain.PaymentLauncher
import com.techullurgy.notemyshow.feature.booking.domain.PaymentOutcome
import com.techullurgy.notemyshow.feature.booking.domain.PaymentSimulator
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch

/**
 * A [PaymentLauncher] backed by an in-app test sheet: used in demo mode and on platforms without a
 * Stripe SDK. Approving or declining settles the intent through [PaymentSimulator], which is what
 * the Stripe webhook would do in production.
 */
@Stable
class TestPaymentController(private val simulator: PaymentSimulator) : PaymentLauncher {

    internal class Request(val payment: PaymentInitDto, val amountLabel: String, val result: CompletableDeferred<PaymentOutcome>)

    internal var request: Request? by mutableStateOf(null)
        private set

    override suspend fun pay(payment: PaymentInitDto, amountLabel: String): PaymentOutcome {
        val pending = Request(payment, amountLabel, CompletableDeferred())
        request = pending
        return try {
            pending.result.await()
        } finally {
            request = null
        }
    }

    internal suspend fun settle(request: Request, succeeded: Boolean) {
        val outcome = when (val r = simulator.settle(request.payment.paymentIntentId, succeeded)) {
            is AppResult.Success -> if (succeeded) PaymentOutcome.Completed else PaymentOutcome.Failed("Card declined")
            is AppResult.Failure -> PaymentOutcome.Failed("Could not reach the payment service")
        }
        request.result.complete(outcome)
    }

    internal fun cancel(request: Request) {
        request.result.complete(PaymentOutcome.Cancelled)
    }
}

@Composable
fun TestPaymentSheetHost(controller: TestPaymentController) {
    val request = controller.request ?: return
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = { controller.cancel(request) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        TestPaymentSheetContent(
            amountLabel = request.amountLabel,
            onApprove = { scope.launch { controller.settle(request, succeeded = true) } },
            onDecline = { scope.launch { controller.settle(request, succeeded = false) } },
        )
    }
}

/** Sheet body: the amount, a test card, and buttons to approve or decline the simulated payment. */
@Composable
internal fun TestPaymentSheetContent(amountLabel: String, onApprove: () -> Unit, onDecline: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = Spacing.xl).padding(bottom = Spacing.xl).navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text("Pay $amountLabel", style = MaterialTheme.typography.titleLarge)
            Tag("TEST MODE")
        }
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text("Visa •••• 4242", style = MaterialTheme.typography.titleMedium)
                Text("Test card · 12/34 · CVC 123", style = MaterialTheme.typography.bodySmall)
            }
        }
        Text(
            "No real money moves. Choose how this payment should end.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        NmsButton("Pay $amountLabel", onApprove, Modifier.fillMaxWidth())
        NmsOutlinedButton("Simulate a declined card", onDecline, Modifier.fillMaxWidth())
    }
}
