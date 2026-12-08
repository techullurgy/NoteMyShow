package com.techullurgy.notemyshow.feature.auth.data

import com.techullurgy.notemyshow.common.dto.LoginRequest
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.common.dto.VerifyOtpRequest
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.getOrNull
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DemoAuthRepositoryTest {
    private val repo = DemoAuthRepository()
    private val code = DemoAuthRepository.DEMO_CODE

    @Test
    fun registrationAlwaysRequiresEmailVerification() = runTest {
        val result = repo.register(RegisterRequest("Asha", "asha@example.com", "9876543210", "secret123")).getOrNull()!!

        assertNull(result.session)
        val challenge = assertNotNull(result.pendingVerification)
        assertEquals(OtpChannel.EMAIL, challenge.channel)
        assertEquals(OtpPurpose.EMAIL_VERIFICATION, challenge.purpose)
        assertEquals("as•••@example.com", challenge.maskedDestination)
        assertEquals(code.length, challenge.codeLength)
    }

    @Test
    fun verifyingRegistrationSignsInWithAVerifiedEmail() = runTest {
        val challenge = repo.register(RegisterRequest("Asha", "asha@example.com", "9876543210", "secret123")).getOrNull()!!.pendingVerification!!

        val session = repo.verifyOtp(OtpPurpose.EMAIL_VERIFICATION, VerifyOtpRequest(challenge.challengeId, code)).getOrNull()!!

        assertEquals("Asha", session.user.name)
        assertTrue(session.user.emailVerified)
        assertEquals("9876543210", session.user.phone)
    }

    @Test
    fun wrongCodeIsAFieldErrorAndKeepsTheChallengeAlive() = runTest {
        val challenge = repo.requestPhoneOtp("9876543210").getOrNull()!!

        val wrong = repo.verifyOtp(OtpPurpose.PHONE_LOGIN, VerifyOtpRequest(challenge.challengeId, "000000"))
        val error = assertIs<AppError.Validation>((wrong as AppResult.Failure).error)
        assertTrue(error.fields.getValue("code").contains(code))

        assertIs<AppResult.Success<*>>(repo.verifyOtp(OtpPurpose.PHONE_LOGIN, VerifyOtpRequest(challenge.challengeId, code)))
    }

    @Test
    fun aChallengeCanOnlyBeUsedOnce() = runTest {
        val challenge = repo.requestPhoneOtp("9876543210").getOrNull()!!
        repo.verifyOtp(OtpPurpose.PHONE_LOGIN, VerifyOtpRequest(challenge.challengeId, code))

        val replay = repo.verifyOtp(OtpPurpose.PHONE_LOGIN, VerifyOtpRequest(challenge.challengeId, code))
        assertEquals(AppResult.Failure(AppError.Server("EXPIRED", "Code expired, request a new one")), replay)
    }

    @Test
    fun unknownChallengeIsExpired() = runTest {
        val result = repo.verifyOtp(OtpPurpose.PHONE_LOGIN, VerifyOtpRequest("nope", code))
        assertEquals("EXPIRED", ((result as AppResult.Failure).error as AppError.Server).code)
    }

    @Test
    fun phoneLoginMasksTheNumberAndVerifiesThePhone() = runTest {
        val challenge = repo.requestPhoneOtp("+919876543210").getOrNull()!!
        assertEquals("******3210", challenge.maskedDestination)
        assertEquals(OtpChannel.SMS, challenge.channel)

        val session = repo.verifyOtp(OtpPurpose.PHONE_LOGIN, VerifyOtpRequest(challenge.challengeId, code)).getOrNull()!!
        assertTrue(session.user.phoneVerified)
    }

    @Test
    fun emailVerificationRequestVerifiesTheEmail() = runTest {
        val challenge = repo.requestEmailVerification("bo@mail.in").getOrNull()!!
        assertEquals("bo•••@mail.in", challenge.maskedDestination)
        val session = repo.verifyOtp(OtpPurpose.EMAIL_VERIFICATION, VerifyOtpRequest(challenge.challengeId, code)).getOrNull()!!
        assertTrue(session.user.emailVerified)
    }

    @Test
    fun loginSignsInDirectlyWithANameFromTheEmail() = runTest {
        val session = repo.login(LoginRequest("asha.rao@example.com", "x")).getOrNull()!!.session!!
        assertEquals("Asha.rao", session.user.name)
        assertEquals("asha.rao@example.com", session.user.email)
    }

    @Test
    fun everyChallengeHasAUniqueId() = runTest {
        val first = repo.requestPhoneOtp("9876543210").getOrNull()!!
        val second = DemoAuthRepository().requestPhoneOtp("9876543210").getOrNull()!!
        assertNotEquals(first.challengeId, second.challengeId)
    }
}
