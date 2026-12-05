package com.techullurgy.notemyshow.feature.booking.domain

import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * State shared by every step of one booking flow (seats → checkout → result).
 * Lives in the booking flow's Koin scope, so it is created when the flow opens and
 * dropped when the flow is popped.
 */
class BookingSession(val showId: String) {

    data class Snapshot(
        val layout: ShowSeatLayoutDto? = null,
        val movieTitle: String = "",
        val theatreName: String = "",
        val booking: BookingDto? = null,
    )

    val snapshot: StateFlow<Snapshot>
        field = MutableStateFlow(Snapshot())

    fun onLayoutLoaded(layout: ShowSeatLayoutDto, movieTitle: String, theatreName: String) =
        snapshot.update { it.copy(layout = layout, movieTitle = movieTitle, theatreName = theatreName) }

    fun onBookingCreated(booking: BookingDto) = snapshot.update { it.copy(booking = booking) }

    fun onBookingUpdated(booking: BookingDto) = snapshot.update { it.copy(booking = booking) }
}
