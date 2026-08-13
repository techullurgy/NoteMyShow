package com.techullurgy.notemyshow.common

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class SeatLayoutCellSerializationTest {

    @Test
    fun `deserialization should work for SeatLayoutCell`() {
        val json = Json { ignoreUnknownKeys = true }

        val jsonString = """
            {
              "rows": 2,
              "cols": 5,
              "layout": "[0;0;P65;270;B],[0;1;P45;270;A],[0;2;NULL],[1;0;NULL],[1;1;P55;270;NA],[1;2;G52;90;A],[2;0;NULL],[2;1;NULL],[2;2;A10;0;B],[3;0;A11;180;A]"
            }
        """.trimIndent()

        val expected = listOf(
            SeatLayoutCell.Seat(0,0,"P65", 270, SeatState.Booked),
            SeatLayoutCell.Seat(0,1,"P45", 270, SeatState.Available),
            SeatLayoutCell.EmptySpace(0,2),
            SeatLayoutCell.EmptySpace(1,0),
            SeatLayoutCell.Seat(1,1, "P55", 270, SeatState.NotAvailable),
            SeatLayoutCell.Seat(1,2, "G52", 90, SeatState.Available),
            SeatLayoutCell.EmptySpace(2,0),
            SeatLayoutCell.EmptySpace(2,1),
            SeatLayoutCell.Seat(2,2,"A10", 0, SeatState.Booked),
            SeatLayoutCell.Seat(3,0,"A11", 180, SeatState.Available)
        )

        val actual = json.decodeFromString<SeatLayoutResponse>(jsonString).layout

        assertEquals(expected, actual)
    }

    @Test
    fun `serialization should work for SeatLayoutCell`() {
        val json = Json { ignoreUnknownKeys = true }

        val layout = listOf(
            SeatLayoutCell.Seat(0,0,"P65", 270, SeatState.Booked),
            SeatLayoutCell.Seat(0,1,"P45", 270, SeatState.Available),
            SeatLayoutCell.EmptySpace(0,2),
            SeatLayoutCell.EmptySpace(1,0),
            SeatLayoutCell.Seat(1,1, "P55", 270, SeatState.NotAvailable),
            SeatLayoutCell.Seat(1,2, "G52", 90, SeatState.Available),
            SeatLayoutCell.EmptySpace(2,0),
            SeatLayoutCell.EmptySpace(2,1),
            SeatLayoutCell.Seat(2,2,"A10", 0, SeatState.Booked),
            SeatLayoutCell.Seat(3,0,"A11", 180, SeatState.Available)
        )

        val actual = json.encodeToString<SeatLayoutResponse>(
            SeatLayoutResponse(
                rows = 2,
                cols = 5,
                layout = layout
            )
        )

        val expected = """{"rows":2,"cols":5,"layout":"[0;0;P65;270;B],[0;1;P45;270;A],[0;2;NULL],[1;0;NULL],[1;1;P55;270;NA],[1;2;G52;90;A],[2;0;NULL],[2;1;NULL],[2;2;A10;0;B],[3;0;A11;180;A]"}"""

        assertEquals(expected, actual)
    }
}