package com.techullurgy.notemyshow.theatre.data

import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.platform.json.PlatformJson
import com.techullurgy.notemyshow.theatre.domain.Screen
import com.techullurgy.notemyshow.theatre.domain.ScreenRepository
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.query.Criteria.where
import org.springframework.data.mongodb.core.query.Query

/** The layout is stored in the shared compact wire format, which keeps 1000-seat halls tiny. */
@Document("screens")
data class ScreenDocument(
    @Id val id: String,
    @Indexed val theatreId: String,
    val name: String,
    val format: String,
    val layout: String,
) {
    fun toDomain() = Screen(id, theatreId, name, format, PlatformJson.decodeFromString<SeatLayoutResponse>(layout))

    companion object {
        fun from(s: Screen) = ScreenDocument(s.id, s.theatreId, s.name, s.format, PlatformJson.encodeToString(s.layout))
    }
}

class MongoScreenRepository(private val mongo: ReactiveMongoTemplate) : ScreenRepository {

    override suspend fun forTheatre(theatreId: String): List<Screen> =
        mongo.find(Query(where("theatreId").`is`(theatreId)), ScreenDocument::class.java).asFlow().toList().map { it.toDomain() }

    override suspend fun findById(id: String): Screen? =
        mongo.findById(id, ScreenDocument::class.java).awaitSingleOrNull()?.toDomain()

    override suspend fun save(screen: Screen): Screen = mongo.save(ScreenDocument.from(screen)).awaitSingle().toDomain()
}
