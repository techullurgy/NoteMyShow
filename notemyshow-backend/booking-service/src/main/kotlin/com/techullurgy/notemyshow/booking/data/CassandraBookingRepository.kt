package com.techullurgy.notemyshow.booking.data

import com.techullurgy.notemyshow.booking.domain.Booking
import com.techullurgy.notemyshow.booking.domain.BookingRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.data.cassandra.core.ReactiveCassandraTemplate
import org.springframework.data.cassandra.core.query.Criteria.where
import org.springframework.data.cassandra.core.query.Query.query

class CassandraBookingRepository(private val cassandra: ReactiveCassandraTemplate) : BookingRepository {

    override suspend fun save(booking: Booking): Booking = coroutineScope {
        val row = BookingRow.from(booking)
        listOf(
            async { cassandra.insert(row).awaitSingle() },
            async { cassandra.insert(UserBookingRow(row.userId, row.createdAt, row.id)).awaitSingle() },
        ).awaitAll()
        booking
    }

    override suspend fun findById(id: String): Booking? =
        cassandra.selectOneById(id, BookingRow::class.java).awaitSingleOrNull()?.toDomain()

    override suspend fun forUser(userId: String, limit: Int): List<Booking> = coroutineScope {
        val refs = cassandra.select(query(where("user_id").`is`(userId)).limit(limit.toLong()), UserBookingRow::class.java)
            .asFlow().toList()
        refs.map { ref -> async { findById(ref.bookingId) } }.awaitAll().filterNotNull()
    }
}
