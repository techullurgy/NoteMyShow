package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserProfileDto(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val emailVerified: Boolean,
    val phoneVerified: Boolean,
    val preferredCityId: String? = null
)

@Serializable
data class UpdateProfileRequest(
    val name: String? = null,
    val preferredCityId: String? = null
)

@Serializable
data class CityDto(
    val id: String,
    val name: String,
    val state: String,
    val latitude: Double,
    val longitude: Double,
    val popular: Boolean = false
)
