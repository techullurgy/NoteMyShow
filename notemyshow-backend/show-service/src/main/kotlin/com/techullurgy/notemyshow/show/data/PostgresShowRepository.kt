package com.techullurgy.notemyshow.show.data

import com.techullurgy.notemyshow.show.domain.Show
import com.techullurgy.notemyshow.show.domain.ShowRepository
import io.r2dbc.spi.Readable
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.r2dbc.core.DatabaseClient
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant

class PostgresShowRepository(private val db: DatabaseClient) : ShowRepository {

    override suspend fun insertIfAbsent(show: Show): Boolean =
        db.sql(
            """
            INSERT INTO shows (id, movie_id, theatre_id, screen_id, screen_name, starts_at, format, language, currency)
            VALUES (:id, :movie, :theatre, :screen, :screenName, :startsAt, :format, :language, :currency)
            ON CONFLICT (id) DO NOTHING
            """.trimIndent(),
        )
            .bind("id", show.id).bind("movie", show.movieId).bind("theatre", show.theatreId)
            .bind("screen", show.screenId).bind("screenName", show.screenName).bind("startsAt", show.startsAt.toOffset())
            .bind("format", show.format).bind("language", show.language).bind("currency", show.currency)
            .fetch().rowsUpdated().awaitSingle() > 0

    override suspend fun findById(id: String): Show? =
        db.sql("SELECT * FROM shows WHERE id = :id").bind("id", id).map(::toShow).one().awaitSingleOrNull()

    override suspend fun forMovie(movieId: String, theatreIds: Collection<String>, from: Instant, until: Instant): List<Show> =
        db.sql(
            "SELECT * FROM shows WHERE movie_id = :movie AND theatre_id IN (:theatres) " +
                "AND starts_at >= :from AND starts_at < :until ORDER BY starts_at",
        )
            .bind("movie", movieId).bind("theatres", theatreIds.toList())
            .bind("from", from.toOffset()).bind("until", until.toOffset())
            .map(::toShow).all().asFlow().toList()

    override suspend fun forTheatre(theatreId: String, from: Instant, until: Instant): List<Show> =
        db.sql("SELECT * FROM shows WHERE theatre_id = :theatre AND starts_at >= :from AND starts_at < :until ORDER BY starts_at")
            .bind("theatre", theatreId).bind("from", from.toOffset()).bind("until", until.toOffset())
            .map(::toShow).all().asFlow().toList()

    private fun Instant.toOffset(): OffsetDateTime = OffsetDateTime.ofInstant(toJavaInstant(), ZoneOffset.UTC)

    private fun toShow(row: Readable) = Show(
        id = row.get("id", String::class.java)!!,
        movieId = row.get("movie_id", String::class.java)!!,
        theatreId = row.get("theatre_id", String::class.java)!!,
        screenId = row.get("screen_id", String::class.java)!!,
        screenName = row.get("screen_name", String::class.java)!!,
        startsAt = row.get("starts_at", OffsetDateTime::class.java)!!.toInstant().toKotlinInstant(),
        format = row.get("format", String::class.java)!!,
        language = row.get("language", String::class.java)!!,
        currency = row.get("currency", String::class.java)!!,
    )
}
