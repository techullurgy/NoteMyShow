package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateUserRequest(val name: String, val email: String, val phoneNumber: String)

@Serializable
data class UserDto(val id: String, val name: String, val email: String, val phoneNumber: String)
