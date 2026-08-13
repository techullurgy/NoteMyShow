package com.techullurgy.notemyshow.payment.integrations

import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable
import org.testcontainers.junit.jupiter.Testcontainers

@EnabledIfEnvironmentVariable(named = "CI", matches = "true")
@Testcontainers
class PaymentIntegrationsMockTest {

}