package com.techullurgy.notemyshow.feature.auth

import com.techullurgy.notemyshow.common.dto.AuthResult
import com.techullurgy.notemyshow.common.dto.AuthSession
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.storage.SessionStore
import com.techullurgy.notemyshow.feature.auth.domain.AuthOutcome
import com.techullurgy.notemyshow.feature.auth.domain.AuthRepository
import com.techullurgy.notemyshow.feature.auth.domain.CredentialValidator
import com.techullurgy.notemyshow.feature.auth.domain.LoginUseCase
import com.techullurgy.notemyshow.feature.auth.domain.VerifyOtpUseCase
import com.techullurgy.notemyshow.testutil.Fixtures
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AuthUseCasesTest {
    private val repository = mock<AuthRepository>()
    private val sessionStore = mock<SessionStore> { every { save(any()) } returns Unit }
    private val session = AuthSession(
        accessToken = "a", refreshToken = "r", expiresInSeconds = 900,
        user = UserProfileDto("u1", "Asha", "asha@example.com", "+919876543210", emailVerified = true, phoneVerified = false),
    )

    @Test
    fun invalidEmailFailsValidationWithoutNetwork() = runTest {
        val result = LoginUseCase(repository, sessionStore, CredentialValidator())("not-an-email", "secret123")

        val error = (result as AppResult.Failure).error
        assertIs<AppError.Validation>(error)
        verifySuspend(exactly(0)) { repository.login(any()) }
    }

    @Test
    fun successfulLoginStoresSession() = runTest {
        everySuspend { repository.login(any()) } returns AppResult.Success(AuthResult(session = session))

        val result = LoginUseCase(repository, sessionStore, CredentialValidator())("asha@example.com", "secret123")

        assertEquals(AuthOutcome.SignedIn, (result as AppResult.Success).value)
        verify { sessionStore.save(session) }
    }

    @Test
    fun unverifiedAccountAsksForVerification() = runTest {
        everySuspend { repository.login(any()) } returns AppResult.Success(AuthResult(pendingVerification = Fixtures.emailChallenge))

        val result = LoginUseCase(repository, sessionStore, CredentialValidator())("asha@example.com", "secret123")

        assertEquals(AuthOutcome.NeedsVerification(Fixtures.emailChallenge), (result as AppResult.Success).value)
        verify(exactly(0)) { sessionStore.save(any()) }
    }

    @Test
    fun incompleteOtpIsRejectedLocally() = runTest {
        val result = VerifyOtpUseCase(repository, sessionStore)(Fixtures.emailChallenge, "123")

        assertIs<AppError.Validation>((result as AppResult.Failure).error)
        verifySuspend(exactly(0)) { repository.verifyOtp(any(), any()) }
    }
}
