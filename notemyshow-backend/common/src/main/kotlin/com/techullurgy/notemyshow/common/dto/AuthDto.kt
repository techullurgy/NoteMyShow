package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val passwordHash: String)

@Serializable
data class LoginResponse(val userId: String, val token: String, val role: String)
