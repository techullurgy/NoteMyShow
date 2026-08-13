package com.techullurgy.notemyshow.common.core

import kotlinx.serialization.Serializable

@Serializable
sealed interface SeatLayoutCell {

    val row: Int
    val col: Int

    @Serializable
    data class Seat(
        override val row: Int,
        override val col: Int,
        val name: String,
        val rotationDegrees: Int,
        val state: SeatState
    ): SeatLayoutCell

    @Serializable
    data class EmptySpace(
        override val row: Int,
        override val col: Int
    ): SeatLayoutCell
}
