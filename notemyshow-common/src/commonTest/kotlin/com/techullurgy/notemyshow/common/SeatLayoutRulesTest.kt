package com.techullurgy.notemyshow.common

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatSection
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class SeatLayoutRulesTest {

    private val cells = listOf(
        SeatLayoutCell.Seat(0, 0, "A1", 0, SeatState.Available),
        SeatLayoutCell.EmptySpace(0, 1),
        SeatLayoutCell.Seat(0, 2, "A2", 0, SeatState.Booked),
        SeatLayoutCell.Seat(1, 0, "B1", 0, SeatState.Available),
    )
    private val sections = listOf(
        SeatSection("rec", "Recliner", 45_000, 0, 0),
        SeatSection("cls", "Classic", 20_000, 1, 1),
    )

    @Test
    fun `price is summed per section of each seat row`() {
        assertEquals(65_000, SeatLayoutRules.priceOf(listOf("A1", "B1"), cells, sections))
    }

    @Test
    fun `unavailable reports booked and unknown seats`() {
        assertEquals(listOf("A2", "Z9"), SeatLayoutRules.unavailable(listOf("A1", "A2", "Z9"), cells))
    }

    @Test
    fun `row labels use first seat letter`() {
        assertEquals(mapOf(0 to "A", 1 to "B"), SeatLayoutRules.rowLabels(cells))
    }

    @Test
    fun `withState only touches named seats`() {
        val updated = SeatLayoutRules.withState(cells, setOf("A1"), SeatState.Booked)
        assertEquals(SeatState.Booked, (updated[0] as SeatLayoutCell.Seat).state)
        assertEquals(cells.drop(1), updated.drop(1))
    }

    @Test
    fun `sections round trip through json`() {
        val json = Json { ignoreUnknownKeys = true }
        val response = SeatLayoutResponse(2, 3, cells, sections)
        assertEquals(response, json.decodeFromString(json.encodeToString(response)))
    }
}
