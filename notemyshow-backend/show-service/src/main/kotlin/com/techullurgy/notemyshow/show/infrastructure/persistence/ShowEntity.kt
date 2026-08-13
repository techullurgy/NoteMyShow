package com.techullurgy.notemyshow.show.infrastructure.persistence

import jakarta.persistence.*
import org.springframework.data.jpa.repository.JpaRepository

@Entity
@Table(name = "shows")
class ShowEntity(
    @Id
    val id: String = "",
    val movieId: String = "",
    val theatreId: String = "",
    val screenId: String = "",
    val startTime: String = "",
    val ticketPrice: Double = 0.0
)

interface ShowJpaRepository : JpaRepository<ShowEntity, String> {
    fun findByMovieId(movieId: String): List<ShowEntity>
    fun findByMovieIdAndTheatreId(movieId: String, theatreId: String): List<ShowEntity>
}
