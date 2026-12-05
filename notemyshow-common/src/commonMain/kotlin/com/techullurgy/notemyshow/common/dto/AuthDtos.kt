package com.techullurgy.notemyshow.common.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String
)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
enum class OtpChannel { SMS, EMAIL }

@Serializable
enum class OtpPurpose { PHONE_LOGIN, EMAIL_VERIFICATION }

@Serializable
data class OtpRequest(val phone: String)

@Serializable
data class EmailVerificationRequest(val email: String)

/** Returned whenever the server sends a one-time code. */
@Serializable
data class OtpChallenge(
    val challengeId: String,
    val channel: OtpChannel,
    val purpose: OtpPurpose,
    val maskedDestination: String,
    val codeLength: Int,
    val expiresInSeconds: Long,
    val resendAfterSeconds: Long
)

@Serializable
data class VerifyOtpRequest(val challengeId: String, val code: String)

@Serializable
data class RefreshTokenRequest(val refreshToken: String)

@Serializable
data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val expiresInSeconds: Long,
    val user: UserProfileDto
)

/**
 * Login and registration either authenticate immediately or require the e-mail to be verified first.
 */
@Serializable
data class AuthResult(
    val session: AuthSession? = null,
    val pendingVerification: OtpChallenge? = null
)
