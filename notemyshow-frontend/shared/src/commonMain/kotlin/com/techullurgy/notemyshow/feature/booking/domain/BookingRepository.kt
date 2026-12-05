package com.techullurgy.notemyshow.feature.booking.domain

import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.core.result.AppResult

interface BookingRepository {
    /** Locks the seats server-side and returns the pending booking with payment details. */
    suspend fun create(showId: String, seats: List<String>): AppResult<BookingDto>
    suspend fun get(bookingId: String): AppResult<BookingDto>
    /** Abandons a pending booking and releases its seat locks. */
    suspend fun cancel(bookingId: String): AppResult<BookingDto>
}
