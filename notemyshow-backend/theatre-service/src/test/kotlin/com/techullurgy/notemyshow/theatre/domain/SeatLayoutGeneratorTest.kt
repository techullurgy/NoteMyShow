package com.techullurgy.notemyshow.theatre.domain

import com.techullurgy.notemyshow.common.dto.SeatLayoutItem
import com.techullurgy.notemyshow.common.exception.DomainException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class SeatLayoutValidatorTest {

    @Test
    fun `validateAndBuildGrid throws DomainException when client provides empty seats list`() {
        assertThrows<DomainException> {
            SeatLayoutValidator.validateAndBuildGrid("screen_101", 5, 10, emptyList())
        }
    }

    @Test
    fun `validateAndBuildGrid builds ScreenSeatGrid when client provides valid seat items`() {
        val clientSeats = listOf(
            SeatLayoutItem(seatNumber = "A1", rowName = "A", columnNumber = 1, gridRow = 0, gridColumn = 0, isAisleSpace = false, category = "VIP", priceMultiplier = 2.0),
            SeatLayoutItem(seatNumber = "", rowName = "A", columnNumber = 0, gridRow = 0, gridColumn = 1, isAisleSpace = true, category = "AISLE", priceMultiplier = 0.0),
            SeatLayoutItem(seatNumber = "A2", rowName = "A", columnNumber = 2, gridRow = 0, gridColumn = 2, isAisleSpace = false, category = "VIP", priceMultiplier = 2.0)
        )

        val grid = SeatLayoutValidator.validateAndBuildGrid("screen_custom_101", 1, 3, clientSeats)

        assertEquals("screen_custom_101", grid.screenId)
        assertEquals(1, grid.totalRows)
        assertEquals(3, grid.totalColumns)
        assertEquals(2, grid.totalSeats) // 2 bookable seats
        assertEquals(3, grid.seats.size)

        val a1 = grid.seats.firstOrNull { it.seatNumber == "A1" }
        assertNotNull(a1)
        assertEquals("VIP", a1.category)
    }
}
