package com.techullurgy.notemyshow.payment

import com.techullurgy.notemyshow.common.events.InitiatePaymentCommand
import com.techullurgy.notemyshow.common.events.PaymentCompletedEvent
import com.techullurgy.notemyshow.payment.domain.PaymentService
import com.techullurgy.notemyshow.payment.infrastructure.stripe.StripePaymentAdapter
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class PaymentControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var paymentService: PaymentService

    @MockitoBean
    private lateinit var stripePaymentAdapter: StripePaymentAdapter

    @Test
    fun `initiatePayment returns 200 OK with PaymentCompletedEvent`() {
        val event = PaymentCompletedEvent("bk_5001", "pay_7001", "txn_9001", 60.0)
        val dummyCommand = InitiatePaymentCommand("bk_5001", "usr_1001", 60.0)
        `when`(paymentService.initiatePayment(any(InitiatePaymentCommand::class.java) ?: dummyCommand)).thenReturn(event)

        mockMvc.perform(
            post("/api/v1/payments/initiate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"bookingId":"bk_5001","userId":"usr_1001","amount":60.0}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.bookingId").value("bk_5001"))
            .andExpect(jsonPath("$.data.paymentId").value("pay_7001"))
    }

    @Test
    fun `stripeWebhook returns 200 OK when webhook signature is verified`() {
        val payload = """{"type":"payment_intent.succeeded"}"""
        val sigHeader = "t=12345,v1=abcdef"
        `when`(paymentService.verifyWebhook(payload, sigHeader)).thenReturn(true)

        mockMvc.perform(
            post("/api/v1/payments/stripe/webhook")
                .header("Stripe-Signature", sigHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("Stripe Webhook signature verified and event processed"))
            .andExpect(jsonPath("$.data").value("PROCESSED"))
    }
}
