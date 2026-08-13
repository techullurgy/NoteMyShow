package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateBookingRequest(
    val userId: String,
    val showId: String,
    val seatNumbers: List<String>,
    val totalAmount: Double
)

@Serializable
data class BookingDto(
    val id: String,
    val userId: String,
    val showId: String,
    val seatNumbers: List<String>,
    val totalAmount: Double,
    val status: String
)
