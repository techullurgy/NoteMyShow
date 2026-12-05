package com.techullurgy.notemyshow.feature.booking.domain

import com.techullurgy.notemyshow.common.dto.PaymentInitDto

sealed interface PaymentOutcome {
    data object Completed : PaymentOutcome
    data object Cancelled : PaymentOutcome
    data class Failed(val message: String) : PaymentOutcome
}

/** Presents a payment UI (Stripe PaymentSheet, or the simulated sheet) and suspends until it closes. */
fun interface PaymentLauncher {
    suspend fun pay(payment: PaymentInitDto, amountLabel: String): PaymentOutcome
}
