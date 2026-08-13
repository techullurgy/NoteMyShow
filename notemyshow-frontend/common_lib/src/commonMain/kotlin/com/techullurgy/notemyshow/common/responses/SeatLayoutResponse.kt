package com.techullurgy.notemyshow.common.responses

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatLayoutSerializer
import kotlinx.serialization.Serializable

@Serializable
data class SeatLayoutResponse(
    val rows: Int,
    val cols: Int,

    @Serializable(with = SeatLayoutSerializer::class)
    val layout: List<SeatLayoutCell>
)
