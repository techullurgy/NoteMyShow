package com.techullurgy.notemyshow.theatre.infrastructure.persistence

import com.techullurgy.notemyshow.common.dto.SeatLayoutItem
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.repository.MongoRepository

@Document(collection = "screens")
class ScreenDocument(
    @Id
    val id: String = "",
    val theatreId: String = "",
    val name: String = "",
    val totalRows: Int = 0,
    val totalColumns: Int = 0,
    val totalSeats: Int = 0,
    val seats: List<SeatLayoutItem> = emptyList()
)

interface ScreenMongoRepository : MongoRepository<ScreenDocument, String> {
    fun findByTheatreId(theatreId: String): List<ScreenDocument>
}
