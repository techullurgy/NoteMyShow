package com.techullurgy.notemyshow.feature.booking.presentation.payment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.feature.booking.domain.PaymentLauncher
import com.techullurgy.notemyshow.feature.booking.domain.PaymentOutcome
import kotlinx.coroutines.CompletableDeferred

/** Stripe PaymentSheet; the server confirms the booking from the Stripe webhook. */
@Composable
actual fun rememberPlatformPaymentLauncher(useTestSheet: Boolean, fallback: PaymentLauncher): PaymentLauncher {
    if (useTestSheet) return fallback
    val context = LocalContext.current
    val bridge = remember { StripeBridge() }
    val sheet = rememberPaymentSheet(bridge::onResult)
    return remember(sheet) {
        PaymentLauncher { payment, _ ->
            PaymentConfiguration.init(context.applicationContext, payment.publishableKey)
            bridge.present(sheet, payment)
        }
    }
}

private class StripeBridge {
    private var pending: CompletableDeferred<PaymentOutcome>? = null

    suspend fun present(sheet: PaymentSheet, payment: PaymentInitDto): PaymentOutcome {
        val deferred = CompletableDeferred<PaymentOutcome>().also { pending = it }
        sheet.presentWithPaymentIntent(
            payment.clientSecret,
            PaymentSheet.Configuration(merchantDisplayName = "NoteMyShow"),
        )
        return deferred.await()
    }

    fun onResult(result: PaymentSheetResult) {
        pending?.complete(
            when (result) {
                is PaymentSheetResult.Completed -> PaymentOutcome.Completed
                is PaymentSheetResult.Canceled -> PaymentOutcome.Cancelled
                is PaymentSheetResult.Failed -> PaymentOutcome.Failed(result.error.localizedMessage ?: "Payment failed")
            },
        )
        pending = null
    }
}
