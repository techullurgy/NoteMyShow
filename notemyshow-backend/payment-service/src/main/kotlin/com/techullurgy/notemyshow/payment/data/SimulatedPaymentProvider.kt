package com.techullurgy.notemyshow.payment.data

import com.techullurgy.notemyshow.payment.domain.PaymentProvider
import com.techullurgy.notemyshow.payment.domain.ProviderIntent
import com.techullurgy.notemyshow.payment.domain.ProviderOutcome
import java.util.UUID

/** Local stand-in for Stripe (no network, no keys): every intent can only be settled via simulate. */
class SimulatedPaymentProvider : PaymentProvider {

    override val publishableKey: String = "pk_test_simulated"

    override suspend fun createIntent(bookingId: String, amountMinor: Long, currency: String): ProviderIntent {
        val id = "pi_sim_" + UUID.randomUUID().toString().replace("-", "").take(20)
        return ProviderIntent(id, "${id}_secret_simulated")
    }

    override suspend fun cancel(paymentIntentId: String) = Unit

    override suspend fun refund(paymentIntentId: String) = Unit

    override fun parseWebhook(payload: String, signature: String?): ProviderOutcome? = null

    override suspend fun simulate(paymentIntentId: String, succeed: Boolean) =
        ProviderOutcome(paymentIntentId, succeed, if (succeed) null else "Your bank declined the payment")
}
