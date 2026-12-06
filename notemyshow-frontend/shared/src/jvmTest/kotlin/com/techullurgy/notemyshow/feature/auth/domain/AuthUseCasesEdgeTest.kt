package com.techullurgy.notemyshow.feature.auth.domain

import com.techullurgy.notemyshow.common.dto.AuthResult
import com.techullurgy.notemyshow.common.dto.LoginRequest
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.RegisterRequest
import com.techullurgy.notemyshow.common.dto.VerifyOtpRequest
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.testutil.FakeSessionStore
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.TestData
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AuthUseCasesEdgeTest {
    private val repository = mock<AuthRepository>()
    private val store = FakeSessionStore()
    private val validator = CredentialValidator()
    private val phoneChallenge = Fixtures.emailChallenge.copy(purpose = OtpPurpose.PHONE_LOGIN)

    private fun AppResult<*>.validationFields() = ((this as AppResult.Failure).error as AppError.Validation).fields

    @Test
    fun loginReportsEveryInvalidFieldAtOnce() = runTest {
        val result = LoginUseCase(repository, store, validator)("nope", "   ")
        assertEquals(setOf("email", "password"), result.validationFields().keys)
        assertEquals("Enter your password", result.validationFields()["password"])
    }

    @Test
    fun loginTrimsTheEmailButNeverThePassword() = runTest {
        everySuspend { repository.login(any()) } returns AppResult.Success(AuthResult(session = TestData.session))
        LoginUseCase(repository, store, validator)("  asha@example.com ", " pass word1 ")
        verifySuspend { repository.login(LoginRequest("asha@example.com", " pass word1 ")) }
    }

    @Test
    fun loginPassesServerErrorsThroughWithoutSaving() = runTest {
        everySuspend { repository.login(any()) } returns AppResult.Failure(AppError.Unauthorized)
        val result = LoginUseCase(repository, store, validator)("asha@example.com", "secret123")
        assertEquals(AppResult.Failure(AppError.Unauthorized), result)
        assertEquals(0, store.saves)
    }

    @Test
    fun emptyAuthResponseIsAnError() = runTest {
        everySuspend { repository.login(any()) } returns AppResult.Success(AuthResult())
        val result = LoginUseCase(repository, store, validator)("asha@example.com", "secret123")
        assertEquals(AppResult.Failure(AppError.Unknown("Empty authentication response")), result)
    }

    @Test
    fun registerValidatesAllFieldsBeforeCallingServer() = runTest {
        val result = RegisterUseCase(repository, store, validator)("A", "bad", "123", "short")
        assertEquals(setOf("name", "email", "phone", "password"), result.validationFields().keys)
        verifySuspend(exactly(0)) { repository.register(any()) }
    }

    @Test
    fun registerSendsCleanedValuesAndAsksForVerification() = runTest {
        everySuspend { repository.register(any()) } returns AppResult.Success(AuthResult(pendingVerification = Fixtures.emailChallenge))
        val result = RegisterUseCase(repository, store, validator)(" Asha ", " asha@example.com ", "98765 43210", "secret123")

        assertEquals(AppResult.Success(AuthOutcome.NeedsVerification(Fixtures.emailChallenge)), result)
        verifySuspend { repository.register(RegisterRequest("Asha", "asha@example.com", "9876543210", "secret123")) }
        assertNull(store.session.value)
    }

    @Test
    fun registerThatSignsInImmediatelyStoresTheSession() = runTest {
        everySuspend { repository.register(any()) } returns AppResult.Success(AuthResult(session = TestData.session))
        val result = RegisterUseCase(repository, store, validator)("Asha", "asha@example.com", "9876543210", "secret123")
        assertEquals(AppResult.Success(AuthOutcome.SignedIn), result)
        assertEquals(TestData.session, store.session.value)
    }

    @Test
    fun phoneOtpIsValidatedAndNormalized() = runTest {
        val invalid = RequestPhoneOtpUseCase(repository, validator)("12345")
        assertEquals(setOf("phone"), invalid.validationFields().keys)

        everySuspend { repository.requestPhoneOtp(any()) } returns AppResult.Success(phoneChallenge)
        assertEquals(AppResult.Success(phoneChallenge), RequestPhoneOtpUseCase(repository, validator)("+91 98765 43210"))
        verifySuspend { repository.requestPhoneOtp("+919876543210") }
    }

    @Test
    fun resendUsesTheChannelOfTheOriginalChallenge() = runTest {
        everySuspend { repository.requestPhoneOtp(any()) } returns AppResult.Success(phoneChallenge)
        everySuspend { repository.requestEmailVerification(any()) } returns AppResult.Success(Fixtures.emailChallenge)
        val resend = ResendOtpUseCase(repository)

        resend(phoneChallenge, "+919876543210")
        resend(Fixtures.emailChallenge, "asha@example.com")

        verifySuspend(exactly(1)) { repository.requestPhoneOtp("+919876543210") }
        verifySuspend(exactly(1)) { repository.requestEmailVerification("asha@example.com") }
    }

    @Test
    fun verifyRejectsTooLongCodesLocally() = runTest {
        val result = VerifyOtpUseCase(repository, store)(Fixtures.emailChallenge, "1234567")
        assertEquals("Incomplete code", result.validationFields()["code"])
        verifySuspend(exactly(0)) { repository.verifyOtp(any(), any()) }
    }

    @Test
    fun verifySavesSessionOnlyOnSuccess() = runTest {
        everySuspend { repository.verifyOtp(any(), any()) } returns AppResult.Failure(AppError.Server("EXPIRED", "x"))
        VerifyOtpUseCase(repository, store)(Fixtures.emailChallenge, "123456")
        assertEquals(0, store.saves)

        everySuspend { repository.verifyOtp(any(), any()) } returns AppResult.Success(TestData.session)
        assertEquals(AppResult.Success(Unit), VerifyOtpUseCase(repository, store)(Fixtures.emailChallenge, "123456"))
        assertEquals(TestData.session, store.session.value)
        verifySuspend { repository.verifyOtp(OtpPurpose.EMAIL_VERIFICATION, VerifyOtpRequest("c1", "123456")) }
    }

    @Test
    fun logoutClearsTheSession() {
        val signedIn = FakeSessionStore(TestData.session)
        LogoutUseCase(signedIn)()
        assertNull(signedIn.session.value)
    }
}
