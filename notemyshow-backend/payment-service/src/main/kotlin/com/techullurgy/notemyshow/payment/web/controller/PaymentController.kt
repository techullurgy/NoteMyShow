package com.techullurgy.notemyshow.payment.web.controller

import com.techullurgy.notemyshow.common.dto.ApiResponse
import com.techullurgy.notemyshow.common.dto.StripeWebhookPayload
import com.techullurgy.notemyshow.common.events.InitiatePaymentCommand
import com.techullurgy.notemyshow.common.events.PaymentCompletedEvent
import com.techullurgy.notemyshow.payment.domain.PaymentService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/payments")
class PaymentController(private val paymentService: PaymentService) {

    @PostMapping("/initiate")
    fun initiatePayment(@RequestBody command: InitiatePaymentCommand): ResponseEntity<ApiResponse<PaymentCompletedEvent>> {
        val event = paymentService.initiatePayment(command)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Stripe SDK PaymentIntent initialized", data = event))
    }

    @PostMapping("/stripe/webhook")
    fun stripeWebhook(
        @RequestBody payload: String,
        @RequestHeader("Stripe-Signature", required = false) sigHeader: String?
    ): ResponseEntity<ApiResponse<String>> {
        val isValid = paymentService.verifyWebhook(payload, sigHeader)
        val statusMsg = if (isValid) "Stripe Webhook signature verified and event processed" else "Invalid Stripe Webhook signature"
        return ResponseEntity.ok(ApiResponse(success = isValid, message = statusMsg, data = "PROCESSED"))
    }
}

