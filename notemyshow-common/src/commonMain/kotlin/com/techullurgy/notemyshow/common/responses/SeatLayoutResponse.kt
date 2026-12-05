package com.techullurgy.notemyshow.common.responses

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatLayoutSerializer
import com.techullurgy.notemyshow.common.core.SeatSection
import kotlinx.serialization.Serializable

/**
 * Compact, wire-friendly seat grid.
 *
 * [layout] is encoded by [SeatLayoutSerializer] as `[row;col;name;rotation;state]` tokens,
 * which keeps payloads tiny for 1000+ seat auditoriums. [sections] groups row ranges into
 * pricing categories (Recliner, Prime, Classic...) and is optional for backwards compatibility.
 */
@Serializable
data class SeatLayoutResponse(
    val rows: Int,
    val cols: Int,

    @Serializable(with = SeatLayoutSerializer::class)
    val layout: List<SeatLayoutCell>,

    val sections: List<SeatSection> = emptyList()
)
