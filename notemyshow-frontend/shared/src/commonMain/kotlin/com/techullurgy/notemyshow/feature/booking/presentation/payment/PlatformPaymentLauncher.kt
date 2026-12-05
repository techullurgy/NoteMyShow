package com.techullurgy.notemyshow.feature.booking.presentation.payment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.techullurgy.notemyshow.feature.booking.domain.PaymentLauncher

/**
 * Returns the native payment UI for this platform (Stripe PaymentSheet on Android) or [fallback]
 * when none exists or [useTestSheet] is set.
 */
@Composable
expect fun rememberPlatformPaymentLauncher(useTestSheet: Boolean, fallback: PaymentLauncher): PaymentLauncher

/** Payment UI is bound to the window, so screens receive it from composition, not from DI. */
val LocalPaymentLauncher = staticCompositionLocalOf<PaymentLauncher> {
    error("No PaymentLauncher provided")
}
