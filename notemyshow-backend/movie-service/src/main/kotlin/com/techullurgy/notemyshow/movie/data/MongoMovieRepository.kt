package com.techullurgy.notemyshow.movie.data

import com.techullurgy.notemyshow.movie.domain.Movie
import com.techullurgy.notemyshow.movie.domain.MovieRepository
import kotlinx.coroutines.reactive.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.query.Criteria.where
import org.springframework.data.mongodb.core.query.Query

class MongoMovieRepository(private val mongo: ReactiveMongoTemplate) : MovieRepository {

    override suspend fun playingIn(cityId: String): List<Movie> =
        mongo.find(Query(where("cityIds").`is`(cityId)), MovieDocument::class.java).asFlow().toList().map { it.toDomain() }

    override suspend fun findById(id: String): Movie? =
        mongo.findById(id, MovieDocument::class.java).awaitSingleOrNull()?.toDomain()

    override suspend fun save(movie: Movie): Movie = mongo.save(MovieDocument.from(movie)).awaitSingle().toDomain()

    override suspend fun count(): Long = mongo.count(Query(), MovieDocument::class.java).awaitSingle()
}
