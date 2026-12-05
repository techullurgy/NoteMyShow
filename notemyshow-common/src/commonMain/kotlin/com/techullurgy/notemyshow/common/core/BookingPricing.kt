package com.techullurgy.notemyshow.common.core

import com.techullurgy.notemyshow.common.dto.PriceBreakdownDto

/** Single pricing rule used by booking-service and shown by clients. All values in minor units. */
object BookingPricing {
    const val CONVENIENCE_FEE_PER_SEAT_MINOR = 3_000L
    const val TAX_PERCENT_ON_FEE = 18

    fun breakdown(ticketsMinor: Long, seatCount: Int, currency: String = "INR"): PriceBreakdownDto {
        val fee = CONVENIENCE_FEE_PER_SEAT_MINOR * seatCount
        val tax = fee * TAX_PERCENT_ON_FEE / 100
        return PriceBreakdownDto(ticketsMinor, fee, tax, ticketsMinor + fee + tax, currency)
    }
}
