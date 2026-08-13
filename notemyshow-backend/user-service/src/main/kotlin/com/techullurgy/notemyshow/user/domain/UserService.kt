package com.techullurgy.notemyshow.user.domain

import com.techullurgy.notemyshow.common.dto.CreateUserRequest
import com.techullurgy.notemyshow.common.dto.UserDto
import com.techullurgy.notemyshow.user.infrastructure.persistence.UserEntity
import com.techullurgy.notemyshow.user.infrastructure.persistence.UserJpaRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class UserService(private val repository: UserJpaRepository) {

    fun createUser(request: CreateUserRequest): UserDto {
        val entity = UserEntity(
            id = UUID.randomUUID().toString(),
            name = request.name,
            email = request.email,
            phoneNumber = request.phoneNumber
        )
        val saved = repository.save(entity)
        return UserDto(saved.id, saved.name, saved.email, saved.phoneNumber)
    }

    fun getUser(id: String): UserDto? {
        val user = repository.findById(id).orElse(null) ?: return null
        return UserDto(user.id, user.name, user.email, user.phoneNumber)
    }
}

