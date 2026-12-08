package com.techullurgy.notemyshow.auth.domain

import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import kotlin.time.Duration
import kotlin.time.Instant

/** What auth-service owns: how to prove who you are. Profiles live in user-service. */
data class Credential(
    val userId: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val roles: Set<String> = emptySet(),
)

data class OtpChallengeRecord(
    val id: String,
    val userId: String,
    val purpose: OtpPurpose,
    val channel: OtpChannel,
    val destination: String,
    val codeHash: String,
    val attemptsLeft: Int,
    val expiresAt: Instant,
)

data class IssuedTokens(val accessToken: String, val refreshToken: String, val expiresIn: Duration)

data class OtpPolicy(
    val codeLength: Int = 6,
    val ttl: Duration,
    val resendCooldown: Duration,
    val maxAttempts: Int = 5,
)

interface CredentialRepository {
    suspend fun findByEmail(email: String): Credential?
    suspend fun findByPhone(phone: String): Credential?
    suspend fun findById(userId: String): Credential?
    suspend fun insert(credential: Credential): Credential
}

interface OtpChallengeStore {
    suspend fun save(challenge: OtpChallengeRecord, ttl: Duration)
    suspend fun find(id: String): OtpChallengeRecord?
    suspend fun delete(id: String)

    /** Starts a cooldown for [destination]; false if one is already running. */
    suspend fun startCooldown(destination: String, cooldown: Duration): Boolean
}

interface RefreshTokenStore {
    suspend fun save(token: String, userId: String, ttl: Duration)
    /** Single use: returns the owner and forgets the token. */
    suspend fun consume(token: String): String?
}

/** user-service, seen from auth. */
interface ProfileDirectory {
    suspend fun create(name: String, email: String, phone: String): UserProfileDto
    suspend fun get(userId: String): UserProfileDto
    suspend fun markVerified(userId: String, channel: OtpChannel): UserProfileDto
}

fun interface OtpSender {
    suspend fun send(channel: OtpChannel, destination: String, code: String, userId: String)
}

interface PasswordHasher {
    fun hash(raw: String): String
    fun matches(raw: String, hash: String): Boolean
}

interface SecretGenerator {
    fun numericCode(length: Int): String
    fun token(): String
    fun id(): String
    fun digest(value: String): String
}

fun interface AccessTokenIssuer {
    fun issue(profile: UserProfileDto, roles: Set<String>): Pair<String, Duration>
}
