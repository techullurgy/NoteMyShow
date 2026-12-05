package com.techullurgy.notemyshow.theatre.data

import com.techullurgy.notemyshow.theatre.domain.Theatre
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table

@Table("theatres")
data class TheatreEntity(
    @Id val id: String,
    val name: String,
    val brand: String,
    val cityId: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val amenities: String,
    val cancellationAvailable: Boolean,
) {
    fun toDomain() = Theatre(
        id, name, brand, cityId, address, latitude, longitude,
        amenities.split(SEPARATOR).filter { it.isNotBlank() }, cancellationAvailable,
    )

    companion object {
        private const val SEPARATOR = "|"

        fun from(t: Theatre) = TheatreEntity(
            t.id, t.name, t.brand, t.cityId, t.address, t.latitude, t.longitude,
            t.amenities.joinToString(SEPARATOR), t.cancellationAvailable,
        )
    }
}
