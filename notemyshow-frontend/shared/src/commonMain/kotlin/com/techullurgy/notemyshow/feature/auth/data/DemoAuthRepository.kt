package com.techullurgy.notemyshow.feature.auth.data

import com.techullurgy.notemyshow.common.dto.AuthResult
import com.techullurgy.notemyshow.common.dto.AuthSession
import com.techullurgy.notemyshow.common.dto.LoginRequest
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.common.dto.VerifyOtpRequest
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.auth.domain.AuthRepository
import kotlinx.coroutines.delay

/**
 * Offline auth: every one-time code is [DEMO_CODE]. Registration always requires e-mail
 * verification, mirroring the real backend flow.
 */
class DemoAuthRepository : AuthRepository {

    private val pending = mutableMapOf<String, UserProfileDto>()

    override suspend fun register(request: RegisterRequest): AppResult<AuthResult> {
        delay(500)
        val user = UserProfileDto("u-${request.email.hashCode()}", request.name, request.email, request.phone, false, false)
        val challenge = challenge(OtpChannel.EMAIL, OtpPurpose.EMAIL_VERIFICATION, mask(request.email))
        pending[challenge.challengeId] = user
        return AppResult.Success(AuthResult(pendingVerification = challenge))
    }

    override suspend fun login(request: LoginRequest): AppResult<AuthResult> {
        delay(500)
        val name = request.email.substringBefore('@').replaceFirstChar { it.uppercase() }
        return AppResult.Success(AuthResult(session = session(UserProfileDto("u-${request.email.hashCode()}", name, request.email, "", true, false))))
    }

    override suspend fun requestPhoneOtp(phone: String): AppResult<OtpChallenge> {
        delay(400)
        val challenge = challenge(OtpChannel.SMS, OtpPurpose.PHONE_LOGIN, "******" + phone.takeLast(4))
        pending[challenge.challengeId] = UserProfileDto("u-${phone.hashCode()}", "Movie Buff", "", phone, false, true)
        return AppResult.Success(challenge)
    }

    override suspend fun requestEmailVerification(email: String): AppResult<OtpChallenge> {
        delay(400)
        val challenge = challenge(OtpChannel.EMAIL, OtpPurpose.EMAIL_VERIFICATION, mask(email))
        pending[challenge.challengeId] = UserProfileDto("u-${email.hashCode()}", "Movie Buff", email, "", false, false)
        return AppResult.Success(challenge)
    }

    override suspend fun verifyOtp(purpose: OtpPurpose, request: VerifyOtpRequest): AppResult<AuthSession> {
        delay(500)
        if (request.code != DEMO_CODE) {
            return AppResult.Failure(AppError.Validation("Incorrect code", mapOf("code" to "Incorrect code. Hint: $DEMO_CODE")))
        }
        val user = pending.remove(request.challengeId) ?: return AppResult.Failure(AppError.Server("EXPIRED", "Code expired, request a new one"))
        val verified = when (purpose) {
            OtpPurpose.PHONE_LOGIN -> user.copy(phoneVerified = true)
            OtpPurpose.EMAIL_VERIFICATION -> user.copy(emailVerified = true)
        }
        return AppResult.Success(session(verified))
    }

    private fun session(user: UserProfileDto) = AuthSession("demo-access", "demo-refresh", 3600, user)

    private fun challenge(channel: OtpChannel, purpose: OtpPurpose, masked: String) =
        OtpChallenge("ch-${counter++}", channel, purpose, masked, DEMO_CODE.length, 300, 30)

    private fun mask(email: String): String = email.take(2) + "•••@" + email.substringAfter('@')

    companion object {
        const val DEMO_CODE = "123456"
        private var counter = 0
    }
}
