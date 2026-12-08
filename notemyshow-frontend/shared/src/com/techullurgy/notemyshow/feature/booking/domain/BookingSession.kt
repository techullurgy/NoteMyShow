package com.techullurgy.notemyshow.feature.booking.domain

import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.onSuccess
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * State shared by every step of one booking flow (seats → checkout → result).
 *
 * Lives in the booking flow's Koin scope. It is only a cache: every step can rebuild what it needs
 * from ids in its route, so losing the scope (e.g. process death) never breaks the flow.
 */
class BookingSession(
    val showId: String,
    val movieTitle: String,
    val theatreName: String,
    private val shows: ShowRepository,
) {
    val layout: StateFlow<ShowSeatLayoutDto?>
        field = MutableStateFlow(null)

    val booking: StateFlow<BookingDto?>
        field = MutableStateFlow(null)

    suspend fun refreshLayout(): AppResult<ShowSeatLayoutDto> =
        shows.seatLayout(showId).onSuccess { layout.value = it }

    suspend fun layoutOrLoad(): AppResult<ShowSeatLayoutDto> =
        layout.value?.let { AppResult.Success(it) } ?: refreshLayout()

    fun onBooking(booking: BookingDto) {
        this.booking.value = booking
    }
}
