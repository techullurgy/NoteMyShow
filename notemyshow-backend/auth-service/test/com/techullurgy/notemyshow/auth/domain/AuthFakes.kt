package com.techullurgy.notemyshow.auth.domain

import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class FixedClock(var now: Instant) : Clock {
    override fun now(): Instant = now
}

class InMemoryCredentials : CredentialRepository {
    val rows = mutableMapOf<String, Credential>()
    override suspend fun findByEmail(email: String) = rows.values.firstOrNull { it.email == email }
    override suspend fun findByPhone(phone: String) = rows.values.firstOrNull { it.phone == phone }
    override suspend fun findById(userId: String) = rows[userId]
    override suspend fun insert(credential: Credential) = credential.also { rows[it.userId] = it }
}

class InMemoryOtpStore : OtpChallengeStore {
    val challenges = mutableMapOf<String, OtpChallengeRecord>()
    val cooldowns = mutableSetOf<String>()
    override suspend fun save(challenge: OtpChallengeRecord, ttl: Duration) { challenges[challenge.id] = challenge }
    override suspend fun find(id: String) = challenges[id]
    override suspend fun delete(id: String) { challenges.remove(id) }
    override suspend fun startCooldown(destination: String, cooldown: Duration) = cooldowns.add(destination)
}

class InMemoryRefreshTokens : RefreshTokenStore {
    val tokens = mutableMapOf<String, String>()
    override suspend fun save(token: String, userId: String, ttl: Duration) { tokens[token] = userId }
    override suspend fun consume(token: String) = tokens.remove(token)
}

class InMemoryProfiles : ProfileDirectory {
    val profiles = mutableMapOf<String, UserProfileDto>()
    override suspend fun create(name: String, email: String, phone: String) =
        UserProfileDto("u${profiles.size + 1}", name, email, phone, emailVerified = false, phoneVerified = false).also { profiles[it.id] = it }
    override suspend fun get(userId: String) = profiles.getValue(userId)
    override suspend fun markVerified(userId: String, channel: OtpChannel) = profiles.getValue(userId)
        .let { if (channel == OtpChannel.EMAIL) it.copy(emailVerified = true) else it.copy(phoneVerified = true) }
        .also { profiles[userId] = it }
}

/** Captures the last code "sent", like reading an SMS. */
class CapturingSender : OtpSender {
    var lastCode: String? = null
    override suspend fun send(channel: OtpChannel, destination: String, code: String, userId: String) { lastCode = code }
}

class PlainHasher : PasswordHasher {
    override fun hash(raw: String) = "h:$raw"
    override fun matches(raw: String, hash: String) = hash == "h:$raw"
}

class CountingSecrets : SecretGenerator {
    private var n = 0
    override fun numericCode(length: Int) = "4".repeat(length - 1) + (n++ % 10)
    override fun token() = "token-${n++}"
    override fun id() = "id-${n++}"
    override fun digest(value: String) = "d:$value"
}

class AuthHarness {
    val clock = FixedClock(Instant.parse("2026-12-05T10:00:00Z"))
    val credentials = InMemoryCredentials()
    val otpStore = InMemoryOtpStore()
    val refresh = InMemoryRefreshTokens()
    val profiles = InMemoryProfiles()
    val sender = CapturingSender()
    val secrets = CountingSecrets()
    val otp = OtpChallenges(otpStore, sender, secrets, OtpPolicy(ttl = 5.minutes, resendCooldown = 1.minutes, maxAttempts = 3), clock)
    val sessions = SessionIssuer({ profile, roles -> "jwt:${profile.id}:${roles.joinToString()}" to 15.minutes }, refresh, secrets, 30.minutes)
    val register = RegisterUseCase(credentials, profiles, PlainHasher(), otp, adminEmails = setOf("admin@nms.app"))
    val login = LoginUseCase(credentials, profiles, PlainHasher(), otp, sessions)
    val verify = VerifyOtpUseCase(otp, credentials, profiles, sessions)
    val requestOtp = RequestOtpUseCase(credentials, otp)
    val refreshSession = RefreshSessionUseCase(refresh, credentials, profiles, sessions)
}
