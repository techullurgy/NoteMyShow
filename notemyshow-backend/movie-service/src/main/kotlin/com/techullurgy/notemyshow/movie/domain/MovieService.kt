package com.techullurgy.notemyshow.movie.domain

import com.techullurgy.notemyshow.common.dto.CreateMovieRequest
import com.techullurgy.notemyshow.common.dto.MovieDto
import com.techullurgy.notemyshow.movie.infrastructure.persistence.MovieEntity
import com.techullurgy.notemyshow.movie.infrastructure.persistence.MovieJpaRepository
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class MovieService(private val repository: MovieJpaRepository) {

    fun createMovie(request: CreateMovieRequest): MovieDto {
        val entity = MovieEntity(
            id = UUID.randomUUID().toString(),
            title = request.title,
            genre = request.genre,
            language = request.language,
            durationMinutes = request.durationMinutes,
            rating = request.rating
        )
        val saved = repository.save(entity)
        return MovieDto(saved.id, saved.title, saved.genre, saved.language, saved.durationMinutes, saved.rating)
    }

    @Cacheable("movies")
    fun getAllMovies(): List<MovieDto> {
        return repository.findAll().map { MovieDto(it.id, it.title, it.genre, it.language, it.durationMinutes, it.rating) }
    }

    @Cacheable(value = ["movie"], key = "#id")
    fun getMovieById(id: String): MovieDto? {
        val movie = repository.findById(id).orElse(null) ?: return null
        return MovieDto(movie.id, movie.title, movie.genre, movie.language, movie.durationMinutes, movie.rating)
    }
}

