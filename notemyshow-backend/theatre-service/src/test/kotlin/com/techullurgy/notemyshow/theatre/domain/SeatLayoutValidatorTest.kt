package com.techullurgy.notemyshow.theatre.domain

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatSection
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.common.sample.SampleSeatLayouts
import com.techullurgy.notemyshow.platform.error.DomainException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SeatLayoutValidatorTest {
    private fun seat(r: Int, c: Int, name: String, state: SeatState = SeatState.Available) = SeatLayoutCell.Seat(r, c, name, 0, state)
    private val sections = listOf(SeatSection("std", "Standard", 15_000, 0, 1))

    @Test
    fun everySampleTemplateIsValid() {
        listOf(0, 1, 2).map { SampleSeatLayouts.forScreen(it) }.forEach {
            SeatLayoutValidator.validate(SeatLayoutResponse(it.rows, it.cols, it.cells, it.sections))
        }
    }

    @Test
    fun reportsEveryProblemByField() {
        val layout = SeatLayoutResponse(
            rows = 2, cols = 2,
            layout = listOf(seat(0, 0, "A1"), seat(0, 0, "A2"), seat(1, 1, "A1", SeatState.Booked), seat(3, 0, "C1")),
            sections = sections,
        )
        val error = assertFailsWith<DomainException.Validation> { SeatLayoutValidator.validate(layout) }
        assertEquals(setOf("bounds", "cells", "names", "state", "sections"), error.fields.keys)
    }

    @Test
    fun seatsMustBeProvidedExplicitly() {
        val error = assertFailsWith<DomainException.Validation> {
            SeatLayoutValidator.validate(SeatLayoutResponse(1, 1, emptyList(), sections))
        }
        assertEquals("Seat layout must be explicitly provided with at least one seat", error.fields["layout"])
    }

    @Test
    fun distancesAreRoundedGreatCircle() {
        assertEquals(0.0, distanceKm(GeoPoint(13.0, 80.0), GeoPoint(13.0, 80.0)))
        assertEquals(111.2, distanceKm(GeoPoint(0.0, 0.0), GeoPoint(1.0, 0.0)))
    }
}
