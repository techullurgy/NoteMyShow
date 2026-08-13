package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable

@Serializable
data class StripeWebhookPayload(val type: String, val paymentIntentId: String, val status: String)
