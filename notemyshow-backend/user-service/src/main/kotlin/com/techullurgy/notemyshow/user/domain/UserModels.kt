package com.techullurgy.notemyshow.user.domain

import com.techullurgy.notemyshow.common.dto.CityDto

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val emailVerified: Boolean = false,
    val phoneVerified: Boolean = false,
    val preferredCityId: String? = null,
)

/** Persistence port; implemented in the data layer. */
interface UserProfileRepository {
    suspend fun findById(id: String): UserProfile?
    suspend fun existsByEmailOrPhone(email: String, phone: String): Boolean
    suspend fun insert(profile: UserProfile): UserProfile
    suspend fun update(profile: UserProfile): UserProfile
}

/** Source of the cities the app operates in. */
fun interface CityCatalog {
    suspend fun cities(): List<CityDto>
}

fun interface IdGenerator {
    fun next(): String
}
