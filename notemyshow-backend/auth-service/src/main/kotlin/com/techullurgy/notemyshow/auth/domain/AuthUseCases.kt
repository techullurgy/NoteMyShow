package com.techullurgy.notemyshow.auth.domain

import com.techullurgy.notemyshow.common.dto.AuthResult
import com.techullurgy.notemyshow.common.dto.AuthSession
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.platform.error.ensure
import kotlin.time.Duration

/** Turns a proven identity into an access token + single-use refresh token. */
class SessionIssuer(
    private val tokens: AccessTokenIssuer,
    private val refreshTokens: RefreshTokenStore,
    private val secrets: SecretGenerator,
    private val refreshTtl: Duration,
) {
    suspend fun issue(profile: UserProfileDto, credential: Credential): AuthSession {
        val (access, expiresIn) = tokens.issue(profile, credential.roles)
        val refresh = secrets.token()
        refreshTokens.save(refresh, profile.id, refreshTtl)
        return AuthSession(access, refresh, expiresIn.inWholeSeconds, profile)
    }
}

private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
private val PHONE = Regex("^\\+?[0-9]{10,15}$")

internal fun normalizePhone(phone: String) = phone.filter { it.isDigit() || it == '+' }

class RegisterUseCase(
    private val credentials: CredentialRepository,
    private val profiles: ProfileDirectory,
    private val hasher: PasswordHasher,
    private val otp: OtpChallenges,
    private val adminEmails: Set<String>,
) {
    suspend operator fun invoke(request: RegisterRequest): AuthResult {
        val email = request.email.trim().lowercase()
        val phone = normalizePhone(request.phone)
        ensure(request.name.isNotBlank(), "name") { "Tell us your name" }
        ensure(EMAIL.matches(email), "email") { "Enter a valid email" }
        ensure(PHONE.matches(phone), "phone") { "Enter a valid phone number" }
        ensure(request.password.length >= 8, "password") { "Use at least 8 characters" }
        if (credentials.findByEmail(email) != null || credentials.findByPhone(phone) != null) {
            throw DomainException.Conflict("An account with this email or phone already exists")
        }
        val profile = profiles.create(request.name.trim(), email, phone)
        val roles = if (email in adminEmails) setOf("ADMIN") else emptySet()
        credentials.insert(Credential(profile.id, email, phone, hasher.hash(request.password), roles))
        return AuthResult(pendingVerification = otp.issue(profile.id, OtpPurpose.EMAIL_VERIFICATION, OtpChannel.EMAIL, email))
    }
}

class LoginUseCase(
    private val credentials: CredentialRepository,
    private val profiles: ProfileDirectory,
    private val hasher: PasswordHasher,
    private val otp: OtpChallenges,
    private val sessions: SessionIssuer,
) {
    suspend operator fun invoke(email: String, password: String): AuthResult {
        val credential = credentials.findByEmail(email.trim().lowercase())
            ?.takeIf { hasher.matches(password, it.passwordHash) }
            ?: throw DomainException.Unauthorized("Invalid email or password")
        val profile = profiles.get(credential.userId)
        if (!profile.emailVerified) {
            return AuthResult(pendingVerification = otp.issue(profile.id, OtpPurpose.EMAIL_VERIFICATION, OtpChannel.EMAIL, credential.email))
        }
        return AuthResult(session = sessions.issue(profile, credential))
    }
}

class RequestOtpUseCase(private val credentials: CredentialRepository, private val otp: OtpChallenges) {
    suspend fun phoneLogin(phone: String): OtpChallenge {
        val credential = credentials.findByPhone(normalizePhone(phone)) ?: throw DomainException.NotFound("An account with this phone number")
        return otp.issue(credential.userId, OtpPurpose.PHONE_LOGIN, OtpChannel.SMS, credential.phone)
    }

    suspend fun emailVerification(email: String): OtpChallenge {
        val credential = credentials.findByEmail(email.trim().lowercase()) ?: throw DomainException.NotFound("An account with this email")
        return otp.issue(credential.userId, OtpPurpose.EMAIL_VERIFICATION, OtpChannel.EMAIL, credential.email)
    }
}

/** A correct code proves the channel (recorded on the profile) and signs the user in. */
class VerifyOtpUseCase(
    private val otp: OtpChallenges,
    private val credentials: CredentialRepository,
    private val profiles: ProfileDirectory,
    private val sessions: SessionIssuer,
) {
    suspend operator fun invoke(purpose: OtpPurpose, challengeId: String, code: String): AuthSession {
        val challenge = otp.verify(challengeId, purpose, code)
        val credential = credentials.findById(challenge.userId) ?: throw DomainException.Unauthorized()
        val profile = profiles.markVerified(credential.userId, challenge.channel)
        return sessions.issue(profile, credential)
    }
}

class RefreshSessionUseCase(
    private val refreshTokens: RefreshTokenStore,
    private val credentials: CredentialRepository,
    private val profiles: ProfileDirectory,
    private val sessions: SessionIssuer,
) {
    suspend operator fun invoke(refreshToken: String): AuthSession {
        val userId = refreshTokens.consume(refreshToken) ?: throw DomainException.Unauthorized("Session expired. Please sign in again.")
        val credential = credentials.findById(userId) ?: throw DomainException.Unauthorized()
        return sessions.issue(profiles.get(userId), credential)
    }
}
