package com.techullurgy.notemyshow.feature.auth.data

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.AuthResult
import com.techullurgy.notemyshow.common.dto.AuthSession
import com.techullurgy.notemyshow.common.dto.EmailVerificationRequest
import com.techullurgy.notemyshow.common.dto.LoginRequest
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.OtpRequest
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.common.dto.VerifyOtpRequest
import com.techullurgy.notemyshow.core.network.safeCall
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.auth.domain.AuthRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class RemoteAuthRepository(private val http: HttpClient) : AuthRepository {

    override suspend fun register(request: RegisterRequest): AppResult<AuthResult> =
        safeCall { http.post(ApiRoutes.Auth.REGISTER) { setBody(request) } }

    override suspend fun login(request: LoginRequest): AppResult<AuthResult> =
        safeCall { http.post(ApiRoutes.Auth.LOGIN) { setBody(request) } }

    override suspend fun requestPhoneOtp(phone: String): AppResult<OtpChallenge> =
        safeCall { http.post(ApiRoutes.Auth.OTP_REQUEST) { setBody(OtpRequest(phone)) } }

    override suspend fun requestEmailVerification(email: String): AppResult<OtpChallenge> =
        safeCall { http.post(ApiRoutes.Auth.EMAIL_VERIFICATION_REQUEST) { setBody(EmailVerificationRequest(email)) } }

    override suspend fun verifyOtp(purpose: OtpPurpose, request: VerifyOtpRequest): AppResult<AuthSession> {
        val route = when (purpose) {
            OtpPurpose.PHONE_LOGIN -> ApiRoutes.Auth.OTP_VERIFY
            OtpPurpose.EMAIL_VERIFICATION -> ApiRoutes.Auth.EMAIL_VERIFY
        }
        return safeCall { http.post(route) { setBody(request) } }
    }
}
