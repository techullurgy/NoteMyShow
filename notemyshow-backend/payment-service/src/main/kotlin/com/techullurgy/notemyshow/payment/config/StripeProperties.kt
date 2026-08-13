package com.techullurgy.notemyshow.payment.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "stripe")
data class StripeProperties(
    val apiKey: String = "sk_test_mock_secret_key_12345",
    val webhookSecret: String = "whsec_mock_webhook_secret_67890"
)
