package com.techullurgy.notemyshow.common.core

/**
 * Wire codes: Available = `A`, Booked = `B`, NotAvailable = `NA`.
 * Seats temporarily locked by another user's checkout are surfaced as [Booked].
 */
enum class SeatState {
    NotAvailable,
    Available,
    Booked
}
