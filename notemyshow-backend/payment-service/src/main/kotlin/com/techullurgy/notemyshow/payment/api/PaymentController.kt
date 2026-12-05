package com.techullurgy.notemyshow.payment.api

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.CreatePaymentIntentCommand
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.common.dto.PaymentStatusDto
import com.techullurgy.notemyshow.common.dto.SimulatePaymentRequest
import com.techullurgy.notemyshow.payment.domain.CancelPaymentUseCase
import com.techullurgy.notemyshow.payment.domain.CreatePaymentIntentUseCase
import com.techullurgy.notemyshow.payment.domain.GetPaymentStatusUseCase
import com.techullurgy.notemyshow.payment.domain.HandleWebhookUseCase
import com.techullurgy.notemyshow.payment.domain.RefundPaymentUseCase
import com.techullurgy.notemyshow.payment.domain.SimulatePaymentUseCase
import com.techullurgy.notemyshow.platform.aop.Audited
import com.techullurgy.notemyshow.platform.security.userId
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController

@RestController
class PaymentController(
    private val status: GetPaymentStatusUseCase,
    private val webhook: HandleWebhookUseCase,
    private val simulate: SimulatePaymentUseCase,
) {
    @GetMapping(ApiRoutes.Payments.STATUS)
    suspend fun status(@AuthenticationPrincipal jwt: Jwt, @PathVariable bookingId: String): PaymentStatusDto =
        status(jwt.userId, bookingId).let { PaymentStatusDto(it.bookingId, it.paymentIntentId, it.status, it.failureReason) }

    /** Raw body: the signature is computed over the exact bytes Stripe sent. */
    @PostMapping(ApiRoutes.Payments.WEBHOOK, consumes = ["application/json"])
    suspend fun stripeWebhook(@RequestBody payload: String, @RequestHeader("Stripe-Signature", required = false) signature: String?): ResponseEntity<Unit> {
        webhook(payload, signature)
        return ResponseEntity.ok().build()
    }

    @Audited("payment.simulate")
    @PostMapping(ApiRoutes.Payments.SIMULATE)
    suspend fun simulate(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable paymentIntentId: String,
        @RequestBody body: SimulatePaymentRequest,
    ): ResponseEntity<Unit> {
        simulate(jwt.userId, paymentIntentId, body.succeeded)
        return ResponseEntity.noContent().build()
    }
}

@RestController
class InternalPaymentController(
    private val createIntent: CreatePaymentIntentUseCase,
    private val cancel: CancelPaymentUseCase,
    private val refund: RefundPaymentUseCase,
) {
    @Audited("payment.intent")
    @PostMapping(ApiRoutes.Internal.PAYMENT_INTENTS)
    suspend fun create(@RequestBody command: CreatePaymentIntentCommand): PaymentInitDto =
        createIntent(command.bookingId, command.userId, command.amountMinor, command.currency)

    @PostMapping(ApiRoutes.Internal.PAYMENT_INTENT_CANCEL)
    suspend fun cancel(@PathVariable paymentIntentId: String): ResponseEntity<Unit> {
        cancel(paymentIntentId)
        return ResponseEntity.noContent().build()
    }

    @Audited("payment.refund")
    @PostMapping(ApiRoutes.Internal.PAYMENT_INTENT_REFUND)
    suspend fun refund(@PathVariable paymentIntentId: String): ResponseEntity<Unit> {
        refund(paymentIntentId)
        return ResponseEntity.noContent().build()
    }
}
