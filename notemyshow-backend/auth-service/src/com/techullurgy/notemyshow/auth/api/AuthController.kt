package com.techullurgy.notemyshow.auth.api

import com.techullurgy.notemyshow.auth.domain.LoginUseCase
import com.techullurgy.notemyshow.auth.domain.RefreshSessionUseCase
import com.techullurgy.notemyshow.auth.domain.RegisterUseCase
import com.techullurgy.notemyshow.auth.domain.RequestOtpUseCase
import com.techullurgy.notemyshow.auth.domain.VerifyOtpUseCase
import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.AuthResult
import com.techullurgy.notemyshow.common.dto.AuthSession
import com.techullurgy.notemyshow.common.dto.EmailVerificationRequest
import com.techullurgy.notemyshow.common.dto.LoginRequest
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.OtpRequest
import com.techullurgy.notemyshow.common.dto.RefreshTokenRequest
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.common.dto.VerifyOtpRequest
import com.techullurgy.notemyshow.platform.aop.Audited
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class AuthController(
    private val register: RegisterUseCase,
    private val login: LoginUseCase,
    private val requestOtp: RequestOtpUseCase,
    private val verifyOtp: VerifyOtpUseCase,
    private val refresh: RefreshSessionUseCase,
) {
    @Audited("auth.register")
    @PostMapping(ApiRoutes.Auth.REGISTER)
    suspend fun register(@RequestBody body: RegisterRequest): AuthResult = register.invoke(body)

    @Audited("auth.login")
    @PostMapping(ApiRoutes.Auth.LOGIN)
    suspend fun login(@RequestBody body: LoginRequest): AuthResult = login.invoke(body.email, body.password)

    @PostMapping(ApiRoutes.Auth.OTP_REQUEST)
    suspend fun phoneOtp(@RequestBody body: OtpRequest): OtpChallenge = requestOtp.phoneLogin(body.phone)

    @PostMapping(ApiRoutes.Auth.EMAIL_VERIFICATION_REQUEST)
    suspend fun emailOtp(@RequestBody body: EmailVerificationRequest): OtpChallenge = requestOtp.emailVerification(body.email)

    @Audited("auth.otp-login")
    @PostMapping(ApiRoutes.Auth.OTP_VERIFY)
    suspend fun verifyPhone(@RequestBody body: VerifyOtpRequest): AuthSession =
        verifyOtp(OtpPurpose.PHONE_LOGIN, body.challengeId, body.code)

    @Audited("auth.email-verified")
    @PostMapping(ApiRoutes.Auth.EMAIL_VERIFY)
    suspend fun verifyEmail(@RequestBody body: VerifyOtpRequest): AuthSession =
        verifyOtp(OtpPurpose.EMAIL_VERIFICATION, body.challengeId, body.code)

    @PostMapping(ApiRoutes.Auth.REFRESH)
    suspend fun refresh(@RequestBody body: RefreshTokenRequest): AuthSession = refresh.invoke(body.refreshToken)
}
