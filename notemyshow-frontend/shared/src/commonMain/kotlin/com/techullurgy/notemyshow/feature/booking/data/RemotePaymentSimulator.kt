package com.techullurgy.notemyshow.feature.booking.data

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.SimulatePaymentRequest
import com.techullurgy.notemyshow.core.network.safeCall
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.booking.domain.PaymentSimulator
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class RemotePaymentSimulator(private val http: HttpClient) : PaymentSimulator {
    override suspend fun settle(paymentIntentId: String, succeeded: Boolean): AppResult<Unit> =
        safeCall { http.post(ApiRoutes.Payments.simulate(paymentIntentId)) { setBody(SimulatePaymentRequest(succeeded)) } }
}
