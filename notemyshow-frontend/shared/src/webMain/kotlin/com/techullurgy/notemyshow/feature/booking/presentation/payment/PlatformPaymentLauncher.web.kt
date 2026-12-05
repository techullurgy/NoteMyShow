package com.techullurgy.notemyshow.feature.booking.presentation.payment

import androidx.compose.runtime.Composable
import com.techullurgy.notemyshow.feature.booking.domain.PaymentLauncher

/** No native Stripe SDK on this target: the in-app test sheet settles intents in test mode. */
@Composable
actual fun rememberPlatformPaymentLauncher(useTestSheet: Boolean, fallback: PaymentLauncher): PaymentLauncher = fallback
