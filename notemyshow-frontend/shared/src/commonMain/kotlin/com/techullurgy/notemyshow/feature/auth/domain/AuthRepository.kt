package com.techullurgy.notemyshow.feature.auth.domain

import com.techullurgy.notemyshow.common.dto.AuthResult
import com.techullurgy.notemyshow.common.dto.AuthSession
import com.techullurgy.notemyshow.common.dto.LoginRequest
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.common.dto.VerifyOtpRequest
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.core.result.AppResult

interface AuthRepository {
    suspend fun register(request: RegisterRequest): AppResult<AuthResult>
    suspend fun login(request: LoginRequest): AppResult<AuthResult>
    suspend fun requestPhoneOtp(phone: String): AppResult<OtpChallenge>
    suspend fun requestEmailVerification(email: String): AppResult<OtpChallenge>
    suspend fun verifyOtp(purpose: OtpPurpose, request: VerifyOtpRequest): AppResult<AuthSession>
}
