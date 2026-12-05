package com.techullurgy.notemyshow.common

import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import kotlin.test.Test
import kotlin.test.assertEquals

class SeatDisplayLabelTest {
    @Test
    fun ordersByRowThenNumber() {
        assertEquals("A2, L7, L8, L12", SeatLayoutRules.displayLabel(listOf("L12", "L7", "A2", "L8")))
    }
}
