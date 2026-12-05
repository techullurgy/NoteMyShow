package com.techullurgy.notemyshow.common.core

import kotlinx.serialization.Serializable

/**
 * A pricing category covering the inclusive grid row range [fromRow]..[toRow].
 * Prices are in minor currency units (paise / cents).
 */
@Serializable
data class SeatSection(
    val id: String,
    val name: String,
    val priceMinor: Long,
    val fromRow: Int,
    val toRow: Int
) {
    operator fun contains(row: Int): Boolean = row in fromRow..toRow
}

fun List<SeatSection>.sectionForRow(row: Int): SeatSection? = firstOrNull { row in it }
