package com.techullurgy.notemyshow.show.infrastructure.persistence

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.repository.MongoRepository

class ShowSeatItem(
    val seatNumber: String = "",
    val rowName: String = "",
    val columnNumber: Int = 0,
    val gridRow: Int = 0,
    val gridColumn: Int = 0,
    val isAisleSpace: Boolean = false,
    val category: String = "REGULAR",
    val price: Double = 0.0,
    var status: String = "AVAILABLE",
    var lockedByBookingId: String? = null
)

@Document(collection = "show_seat_layouts")
class ShowSeatLayoutDocument(
    @Id
    val showId: String = "",
    val movieId: String = "",
    val theatreId: String = "",
    val screenId: String = "",
    val seats: List<ShowSeatItem> = emptyList()
)

interface ShowSeatLayoutMongoRepository : MongoRepository<ShowSeatLayoutDocument, String>
