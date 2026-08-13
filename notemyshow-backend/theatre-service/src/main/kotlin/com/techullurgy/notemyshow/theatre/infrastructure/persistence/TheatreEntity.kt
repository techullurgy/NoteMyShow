package com.techullurgy.notemyshow.theatre.infrastructure.persistence

import jakarta.persistence.*
import org.springframework.data.jpa.repository.JpaRepository

@Entity
@Table(name = "theatres")
class TheatreEntity(
    @Id
    val id: String = "",
    val name: String = "",
    val city: String = "",
    val address: String = "",
    val totalScreens: Int = 0
)

interface TheatreJpaRepository : JpaRepository<TheatreEntity, String>
