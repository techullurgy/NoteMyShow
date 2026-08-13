package com.techullurgy.notemyshow.theatre.domain

import com.techullurgy.notemyshow.common.dto.ScreenSeatGrid
import com.techullurgy.notemyshow.common.dto.SeatLayoutItem
import com.techullurgy.notemyshow.common.exception.DomainException

object SeatLayoutValidator {

    fun validateAndBuildGrid(
        screenId: String,
        totalRows: Int,
        totalColumns: Int,
        seats: List<SeatLayoutItem>
    ): ScreenSeatGrid {
        if (seats.isEmpty()) {
            throw DomainException("Seat layout list 'seats' must be explicitly provided by the client when creating a screen")
        }

        val bookableCount = seats.count { !it.isAisleSpace }
        return ScreenSeatGrid(
            screenId = screenId,
            totalRows = totalRows,
            totalColumns = totalColumns,
            totalSeats = bookableCount,
            seats = seats
        )
    }
}

