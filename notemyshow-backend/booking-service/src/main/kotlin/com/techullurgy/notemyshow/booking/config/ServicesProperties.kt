package com.techullurgy.notemyshow.booking.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "services")
data class ServicesProperties(
    val userServiceUrl: String = "http://localhost:8082",
    val movieServiceUrl: String = "http://localhost:8083",
    val showServiceUrl: String = "http://localhost:8085",
    val paymentServiceUrl: String = "http://localhost:8086"
)
