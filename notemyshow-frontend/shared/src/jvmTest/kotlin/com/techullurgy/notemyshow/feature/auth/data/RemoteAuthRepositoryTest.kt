package com.techullurgy.notemyshow.feature.auth.data

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.LoginRequest
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.common.dto.VerifyOtpRequest
import com.techullurgy.notemyshow.core.network.AppJson
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.MockHttp
import com.techullurgy.notemyshow.testutil.TestData
import com.techullurgy.notemyshow.testutil.bodyText
import com.techullurgy.notemyshow.testutil.ok
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class RemoteAuthRepositoryTest {
    private val challengeJson = AppJson.encodeToString(com.techullurgy.notemyshow.common.dto.OtpChallenge.serializer(), Fixtures.emailChallenge)
    private val sessionJson = AppJson.encodeToString(com.techullurgy.notemyshow.common.dto.AuthSession.serializer(), TestData.session)

    private fun http(body: String) = MockHttp { ok(body) }

    @Test
    fun registerPostsTheForm() = runTest {
        val http = http("""{"pendingVerification":$challengeJson}""")
        val result = RemoteAuthRepository(http.client).register(RegisterRequest("Asha", "a@b.co", "9876543210", "secret123"))

        assertEquals(Fixtures.emailChallenge, (result as AppResult.Success).value.pendingVerification)
        assertEquals(HttpMethod.Post, http.last.method)
        assertEquals(ApiRoutes.Auth.REGISTER, http.last.url.encodedPath)
        assertEquals("""{"name":"Asha","email":"a@b.co","phone":"9876543210","password":"secret123"}""", http.last.bodyText)
    }

    @Test
    fun loginPostsCredentials() = runTest {
        val http = http("""{"session":$sessionJson}""")
        val result = RemoteAuthRepository(http.client).login(LoginRequest("a@b.co", "pw"))

        assertEquals(TestData.session, (result as AppResult.Success).value.session)
        assertEquals(ApiRoutes.Auth.LOGIN, http.last.url.encodedPath)
        assertEquals("""{"email":"a@b.co","password":"pw"}""", http.last.bodyText)
    }

    @Test
    fun otpRequestsUseTheirOwnEndpoints() = runTest {
        val http = http(challengeJson)
        val repo = RemoteAuthRepository(http.client)

        repo.requestPhoneOtp("9876543210")
        assertEquals(ApiRoutes.Auth.OTP_REQUEST, http.last.url.encodedPath)
        assertEquals("""{"phone":"9876543210"}""", http.last.bodyText)

        repo.requestEmailVerification("a@b.co")
        assertEquals(ApiRoutes.Auth.EMAIL_VERIFICATION_REQUEST, http.last.url.encodedPath)
        assertEquals("""{"email":"a@b.co"}""", http.last.bodyText)
    }

    @Test
    fun verificationRouteDependsOnPurpose() = runTest {
        val http = http(sessionJson)
        val repo = RemoteAuthRepository(http.client)
        val request = VerifyOtpRequest("c1", "123456")

        assertEquals(AppResult.Success(TestData.session), repo.verifyOtp(OtpPurpose.PHONE_LOGIN, request))
        assertEquals(ApiRoutes.Auth.OTP_VERIFY, http.last.url.encodedPath)

        repo.verifyOtp(OtpPurpose.EMAIL_VERIFICATION, request)
        assertEquals(ApiRoutes.Auth.EMAIL_VERIFY, http.last.url.encodedPath)
        assertEquals("""{"challengeId":"c1","code":"123456"}""", http.last.bodyText)
    }
}
