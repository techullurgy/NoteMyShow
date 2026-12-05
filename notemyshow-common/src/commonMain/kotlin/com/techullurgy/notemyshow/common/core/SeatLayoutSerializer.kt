package com.techullurgy.notemyshow.common.core

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object SeatLayoutSerializer: KSerializer<List<SeatLayoutCell>> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("SeatLayout", PrimitiveKind.STRING)

    override fun serialize(
        encoder: Encoder,
        value: List<SeatLayoutCell>
    ) {
        val layout = value.joinToString(",") { cell ->
            when (cell) {
                is SeatLayoutCell.EmptySpace -> "[${cell.row};${cell.col};NULL]"

                is SeatLayoutCell.Seat -> {
                    val state = when (cell.state) {
                        SeatState.Available -> "A"
                        SeatState.Booked -> "B"
                        SeatState.NotAvailable -> "NA"
                    }

                    "[${cell.row};${cell.col};${cell.name};${cell.rotationDegrees};$state]"
                }
            }
        }

        encoder.encodeString(layout)
    }

    override fun deserialize(decoder: Decoder): List<SeatLayoutCell> {
        val value = decoder.decodeString()

        if (value.isBlank()) {
            return emptyList()
        }

        return Regex("""\[(.*?)]""")
            .findAll(value)
            .map { parseCell(it.groupValues[1]) }
            .toList()
    }

    private fun parseCell(value: String): SeatLayoutCell {
        val parts = value.split(';')

        if (parts.size < 3) {
            throw SerializationException("Invalid seat: [$value]")
        }

        if (parts[2] == "NULL") {
            return SeatLayoutCell.EmptySpace(parts[0].toInt(), parts[1].toInt())
        }

        if (parts.size != 5) {
            throw SerializationException("Invalid seat: [$value]")
        }

        return SeatLayoutCell.Seat(
            row = parts[0].toInt(),
            col = parts[1].toInt(),
            name = parts[2],
            rotationDegrees = parts[3].toInt(),
            state = when (parts[4]) {
                "A" -> SeatState.Available
                "B" -> SeatState.Booked
                "NA" -> SeatState.NotAvailable
                else -> throw SerializationException("Unknown seat state: ${parts[4]}")
            }
        )
    }
}