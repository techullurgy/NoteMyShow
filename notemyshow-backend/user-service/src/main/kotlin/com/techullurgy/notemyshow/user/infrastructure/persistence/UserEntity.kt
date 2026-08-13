package com.techullurgy.notemyshow.user.infrastructure.persistence

import jakarta.persistence.*
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

@Entity
@Table(name = "users")
class UserEntity(
    @Id
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = ""
)

interface UserJpaRepository : JpaRepository<UserEntity, String> {
    fun findByEmail(email: String): Optional<UserEntity>
}
