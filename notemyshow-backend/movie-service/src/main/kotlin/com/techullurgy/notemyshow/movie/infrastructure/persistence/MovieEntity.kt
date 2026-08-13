package com.techullurgy.notemyshow.movie.infrastructure.persistence

import jakarta.persistence.*
import org.springframework.data.jpa.repository.JpaRepository

@Entity
@Table(name = "movies")
class MovieEntity(
    @Id
    val id: String = "",
    val title: String = "",
    val genre: String = "",
    val language: String = "",
    val durationMinutes: Int = 0,
    val rating: Double = 0.0
)

interface MovieJpaRepository : JpaRepository<MovieEntity, String>
