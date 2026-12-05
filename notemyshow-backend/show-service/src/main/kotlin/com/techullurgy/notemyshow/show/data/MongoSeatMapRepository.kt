package com.techullurgy.notemyshow.show.data

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.platform.json.PlatformJson
import com.techullurgy.notemyshow.show.domain.SeatCounts
import com.techullurgy.notemyshow.show.domain.SeatMap
import com.techullurgy.notemyshow.show.domain.SeatMapRepository
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.query.Criteria.where
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update

/** One document per show: the scaled template plus a set of sold seats grown with `$addToSet`. */
@Document("show_seat_maps")
data class SeatMapDocument(
    @Id val showId: String,
    val layout: String,
    val bookedSeats: List<String>,
    val totalSeats: Int,
    val minPriceMinor: Long,
)

class MongoSeatMapRepository(private val mongo: ReactiveMongoTemplate) : SeatMapRepository {

    override suspend fun save(seatMap: SeatMap) {
        val template = seatMap.template
        mongo.save(
            SeatMapDocument(
                showId = seatMap.showId,
                layout = PlatformJson.encodeToString(template),
                bookedSeats = seatMap.bookedSeats.sorted(),
                totalSeats = template.layout.count { it is SeatLayoutCell.Seat },
                minPriceMinor = template.sections.minOfOrNull { it.priceMinor } ?: 0,
            ),
        ).awaitSingle()
    }

    override suspend fun find(showId: String): SeatMap? =
        mongo.findById(showId, SeatMapDocument::class.java).awaitSingleOrNull()?.let {
            SeatMap(it.showId, PlatformJson.decodeFromString<SeatLayoutResponse>(it.layout), it.bookedSeats.toSet())
        }

    override suspend fun counts(showIds: Collection<String>): Map<String, SeatCounts> {
        if (showIds.isEmpty()) return emptyMap()
        val query = Query(where("_id").`in`(showIds)).apply { fields().exclude("layout") }
        return mongo.find(query, SeatMapDocument::class.java).asFlow().toList()
            .associate { it.showId to SeatCounts(it.totalSeats, it.bookedSeats.size, it.minPriceMinor) }
    }

    override suspend fun markBooked(showId: String, seats: Collection<String>) {
        mongo.updateFirst(
            Query(where("_id").`is`(showId)),
            Update().addToSet("bookedSeats").each(*seats.toTypedArray()),
            SeatMapDocument::class.java,
        ).awaitSingle()
    }
}
