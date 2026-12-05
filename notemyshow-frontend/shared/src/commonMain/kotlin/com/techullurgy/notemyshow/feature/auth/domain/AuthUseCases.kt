package com.techullurgy.notemyshow.feature.auth.domain

import com.techullurgy.notemyshow.common.dto.AuthResult
import com.techullurgy.notemyshow.common.dto.LoginRequest
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.common.dto.VerifyOtpRequest
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.storage.SessionStore
import com.techullurgy.notemyshow.feature.auth.domain.CredentialValidator.Companion.FIELD_EMAIL
import com.techullurgy.notemyshow.feature.auth.domain.CredentialValidator.Companion.FIELD_NAME
import com.techullurgy.notemyshow.feature.auth.domain.CredentialValidator.Companion.FIELD_PASSWORD
import com.techullurgy.notemyshow.feature.auth.domain.CredentialValidator.Companion.FIELD_PHONE

/** Result of an authentication attempt that may need a follow-up OTP. */
sealed interface AuthOutcome {
    data object SignedIn : AuthOutcome
    data class NeedsVerification(val challenge: OtpChallenge) : AuthOutcome
}

private fun validation(fields: Map<String, String?>): AppResult.Failure? {
    val errors = fields.filterValues { it != null }.mapValues { it.value!! }
    return if (errors.isEmpty()) null else AppResult.Failure(AppError.Validation("Please fix the highlighted fields", errors))
}

private fun SessionStore.complete(result: AuthResult): AppResult<AuthOutcome> {
    result.session?.let { save(it); return AppResult.Success(AuthOutcome.SignedIn) }
    result.pendingVerification?.let { return AppResult.Success(AuthOutcome.NeedsVerification(it)) }
    return AppResult.Failure(AppError.Unknown("Empty authentication response"))
}

class LoginUseCase(
    private val repository: AuthRepository,
    private val sessionStore: SessionStore,
    private val validator: CredentialValidator,
) {
    suspend operator fun invoke(email: String, password: String): AppResult<AuthOutcome> {
        val passwordError = if (password.isBlank()) "Enter your password" else null
        validation(mapOf(FIELD_EMAIL to validator.email(email), FIELD_PASSWORD to passwordError))?.let { return it }
        return when (val result = repository.login(LoginRequest(email.trim(), password))) {
            is AppResult.Success -> sessionStore.complete(result.value)
            is AppResult.Failure -> result
        }
    }
}

class RegisterUseCase(
    private val repository: AuthRepository,
    private val sessionStore: SessionStore,
    private val validator: CredentialValidator,
) {
    suspend operator fun invoke(name: String, email: String, phone: String, password: String): AppResult<AuthOutcome> {
        validation(
            mapOf(
                FIELD_NAME to validator.name(name),
                FIELD_EMAIL to validator.email(email),
                FIELD_PHONE to validator.phone(phone),
                FIELD_PASSWORD to validator.password(password),
            )
        )?.let { return it }
        val request = RegisterRequest(name.trim(), email.trim(), validator.normalizePhone(phone), password)
        return when (val result = repository.register(request)) {
            is AppResult.Success -> sessionStore.complete(result.value)
            is AppResult.Failure -> result
        }
    }
}

class RequestPhoneOtpUseCase(private val repository: AuthRepository, private val validator: CredentialValidator) {
    suspend operator fun invoke(phone: String): AppResult<OtpChallenge> {
        validation(mapOf(FIELD_PHONE to validator.phone(phone)))?.let { return it }
        return repository.requestPhoneOtp(validator.normalizePhone(phone))
    }
}

class ResendOtpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(challenge: OtpChallenge, destination: String): AppResult<OtpChallenge> =
        when (challenge.purpose) {
            OtpPurpose.PHONE_LOGIN -> repository.requestPhoneOtp(destination)
            OtpPurpose.EMAIL_VERIFICATION -> repository.requestEmailVerification(destination)
        }
}

class VerifyOtpUseCase(private val repository: AuthRepository, private val sessionStore: SessionStore) {
    suspend operator fun invoke(challenge: OtpChallenge, code: String): AppResult<Unit> {
        if (code.length != challenge.codeLength) {
            return AppResult.Failure(AppError.Validation("Enter the ${challenge.codeLength}-digit code", mapOf("code" to "Incomplete code")))
        }
        return when (val result = repository.verifyOtp(challenge.purpose, VerifyOtpRequest(challenge.challengeId, code))) {
            is AppResult.Success -> { sessionStore.save(result.value); AppResult.Success(Unit) }
            is AppResult.Failure -> result
        }
    }
}

class LogoutUseCase(private val sessionStore: SessionStore) {
    operator fun invoke() = sessionStore.clear()
}
