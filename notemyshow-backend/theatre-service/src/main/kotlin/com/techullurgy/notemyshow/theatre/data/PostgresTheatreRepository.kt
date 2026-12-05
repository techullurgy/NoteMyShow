package com.techullurgy.notemyshow.theatre.data

import com.techullurgy.notemyshow.theatre.domain.Theatre
import com.techullurgy.notemyshow.theatre.domain.TheatreRepository
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import org.springframework.data.relational.core.query.Criteria.where
import org.springframework.data.relational.core.query.Query
import org.springframework.data.relational.core.query.Query.query

class PostgresTheatreRepository(private val template: R2dbcEntityTemplate) : TheatreRepository {

    override suspend fun inCity(cityId: String): List<Theatre> =
        template.select(query(where("city_id").`is`(cityId)), TheatreEntity::class.java).asFlow().toList().map { it.toDomain() }

    override suspend fun findById(id: String): Theatre? =
        template.selectOne(query(where("id").`is`(id)), TheatreEntity::class.java).awaitSingleOrNull()?.toDomain()

    override suspend fun insert(theatre: Theatre): Theatre = template.insert(TheatreEntity.from(theatre)).awaitSingle().toDomain()

    override suspend fun count(): Long = template.count(Query.empty(), TheatreEntity::class.java).awaitSingle()
}
