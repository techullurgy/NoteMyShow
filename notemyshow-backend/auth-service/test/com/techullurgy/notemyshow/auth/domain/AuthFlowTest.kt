package com.techullurgy.notemyshow.auth.domain

import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.platform.error.DomainException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes

class AuthFlowTest {
    private val h = AuthHarness()
    private val request = RegisterRequest("Asha", "Asha@Example.com", "+91 98765 43210", "s3cret-pass")

    @Test
    fun registrationRequiresEmailVerificationThenSignsIn() = runTest {
        val challenge = assertNotNull(h.register(request).pendingVerification)
        assertEquals(OtpChannel.EMAIL, challenge.channel)
        assertEquals("a•••@example.com", challenge.maskedDestination)

        val session = h.verify(OtpPurpose.EMAIL_VERIFICATION, challenge.challengeId, h.sender.lastCode!!)
        assertTrue(session.user.emailVerified)
        assertEquals("jwt:u1:", session.accessToken)
    }

    @Test
    fun duplicateAccountsAreRejected() = runTest {
        h.register(request)
        assertFailsWith<DomainException.Conflict> { h.register(request.copy(email = "other@example.com")) }
    }

    @Test
    fun weakInputIsRejectedPerField() = runTest {
        val error = assertFailsWith<DomainException.Validation> { h.register(request.copy(password = "short")) }
        assertEquals(setOf("password"), error.fields.keys)
    }

    @Test
    fun unverifiedLoginGetsAChallengeInsteadOfASession() = runTest {
        h.register(request)
        h.otpStore.cooldowns.clear()
        val result = h.login("asha@example.com", "s3cret-pass")
        assertNull(result.session)
        assertNotNull(result.pendingVerification)
    }

    @Test
    fun wrongPasswordIsUnauthorized() = runTest {
        h.register(request)
        assertFailsWith<DomainException.Unauthorized> { h.login("asha@example.com", "nope-nope") }
    }

    @Test
    fun wrongCodesBurnTheAttemptBudget() = runTest {
        val challenge = h.register(request).pendingVerification!!
        repeat(2) {
            assertFailsWith<DomainException.Validation> { h.verify(OtpPurpose.EMAIL_VERIFICATION, challenge.challengeId, "000000") }
        }
        val last = assertFailsWith<DomainException.Validation> { h.verify(OtpPurpose.EMAIL_VERIFICATION, challenge.challengeId, "000000") }
        assertTrue(last.message.startsWith("Too many"))
        assertFailsWith<DomainException.Validation> { h.verify(OtpPurpose.EMAIL_VERIFICATION, challenge.challengeId, h.sender.lastCode!!) }
    }

    @Test
    fun expiredCodesAreRejected() = runTest {
        val challenge = h.register(request).pendingVerification!!
        h.clock.now = h.clock.now + 6.minutes
        assertFailsWith<DomainException.Validation> { h.verify(OtpPurpose.EMAIL_VERIFICATION, challenge.challengeId, h.sender.lastCode!!) }
    }

    @Test
    fun resendIsThrottledPerDestination() = runTest {
        h.register(request)
        assertFailsWith<DomainException.Conflict> { h.requestOtp.emailVerification("asha@example.com") }
    }

    @Test
    fun phoneLoginUsesTheNormalisedNumber() = runTest {
        h.register(request)
        val challenge = h.requestOtp.phoneLogin("+919876543210")
        assertEquals(OtpPurpose.PHONE_LOGIN, challenge.purpose)
        val session = h.verify(OtpPurpose.PHONE_LOGIN, challenge.challengeId, h.sender.lastCode!!)
        assertTrue(session.user.phoneVerified)
    }

    @Test
    fun refreshTokensAreSingleUse() = runTest {
        val challenge = h.register(request.copy(email = "admin@nms.app")).pendingVerification!!
        val session = h.verify(OtpPurpose.EMAIL_VERIFICATION, challenge.challengeId, h.sender.lastCode!!)
        assertEquals("jwt:u1:ADMIN", session.accessToken)
        val rotated = h.refreshSession(session.refreshToken)
        assertTrue(rotated.refreshToken != session.refreshToken)
        assertFailsWith<DomainException.Unauthorized> { h.refreshSession(session.refreshToken) }
    }
}
