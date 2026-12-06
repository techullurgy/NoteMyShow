package com.techullurgy.notemyshow.feature.auth.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.auth.domain.AuthRepository
import com.techullurgy.notemyshow.feature.auth.domain.ResendOtpUseCase
import com.techullurgy.notemyshow.feature.auth.domain.VerifyOtpUseCase
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginAction
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginContent
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginState
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpScreen
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpViewModel
import com.techullurgy.notemyshow.testutil.FakeSessionStore
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.TestData
import com.techullurgy.notemyshow.testutil.themed
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AuthScreensUiTest {

    @Test
    fun loginForwardsTypingSubmitAndNavigation() = runComposeUiTest {
        val actions = mutableListOf<LoginAction>()
        var phone = 0
        var register = 0
        // A tiny reducer stands in for the ViewModel so typed text sticks, as on the real screen.
        var state by mutableStateOf(LoginState())
        themed {
            LoginContent(state, { action ->
                actions += action
                state = when (action) {
                    is LoginAction.EmailChanged -> state.copy(email = action.value)
                    is LoginAction.PasswordChanged -> state.copy(password = action.value)
                    LoginAction.Submit -> state
                }
            }, { phone++ }, { register++ })
        }

        onNodeWithText("E-mail").performTextInput("asha@example.com")
        onNodeWithText("Password").performTextInput("pw")
        onNodeWithText("Sign in").performClick()
        onNodeWithText("Continue with mobile OTP").performClick()
        onNodeWithText("New here? Create an account").performClick()

        assertEquals(
            listOf(LoginAction.EmailChanged("asha@example.com"), LoginAction.PasswordChanged("pw"), LoginAction.Submit),
            actions,
        )
        assertEquals(1, phone)
        assertEquals(1, register)
    }

    @Test
    fun loginShowsFieldErrorsAndMessage() = runComposeUiTest {
        val state = LoginState(
            email = "bad",
            fieldErrors = mapOf("email" to "Enter a valid e-mail", "password" to "Password is required"),
            message = "Invalid credentials",
        )
        themed { LoginContent(state, {}, {}, {}) }

        onNodeWithText("Enter a valid e-mail").assertIsDisplayed()
        onNodeWithText("Password is required").assertIsDisplayed()
        onNodeWithText("Invalid credentials").assertIsDisplayed()
    }

    @Test
    fun loadingLoginHidesSignInLabel() = runComposeUiTest {
        val actions = mutableListOf<LoginAction>()
        themed { LoginContent(LoginState(loading = true), { actions += it }, {}, {}) }

        onNodeWithText("Sign in").assertDoesNotExist()
        onNodeWithText("Continue with mobile OTP").assertIsDisplayed()
        assertTrue(actions.isEmpty())
    }

    private val repository = mock<AuthRepository>()
    private fun verifyVm(challenge: com.techullurgy.notemyshow.common.dto.OtpChallenge) =
        VerifyOtpViewModel(challenge, "asha@example.com", VerifyOtpUseCase(repository, FakeSessionStore()), ResendOtpUseCase(repository))

    @Test
    fun verifyButtonStaysDisabledUntilTheCodeIsComplete() = runComposeUiTest {
        val vm = verifyVm(Fixtures.emailChallenge)
        var backs = 0
        themed { VerifyOtpScreen(Fixtures.emailChallenge, "asha@example.com", { backs++ }, vm) }

        onNodeWithText("Enter the code").assertIsDisplayed()
        onNode(hasText("a***@example.com", substring = true)).assertIsDisplayed()
        onNodeWithText("Verify e-mail").assertIsNotEnabled()
        onNode(hasSetTextAction()).performTextReplacement("12345")
        onNodeWithText("Verify e-mail").assertIsNotEnabled()
        onNode(hasText("Resend available in", substring = true)).assertIsDisplayed()
        onNodeWithContentDescription("Back").performClick()
        assertEquals(1, backs)
    }

    @Test
    fun smsChallengeUsesContinueWordingAndCanResendImmediately() = runComposeUiTest {
        val sms = Fixtures.emailChallenge.copy(
            channel = OtpChannel.SMS, purpose = OtpPurpose.PHONE_LOGIN, maskedDestination = "+91 ••••• 43210", resendAfterSeconds = 0,
        )
        everySuspend { repository.requestPhoneOtp(any()) } returns AppResult.Success(sms.copy(challengeId = "c2", resendAfterSeconds = 30))
        themed { VerifyOtpScreen(sms, "+919876543210", {}, verifyVm(sms)) }

        onNodeWithText("Verify & continue").assertIsNotEnabled()
        onNodeWithText("Resend code").performClick()
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("Resend available in", substring = true)).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun wrongCodeShowsTheServerError() = runComposeUiTest {
        everySuspend { repository.verifyOtp(any(), any()) } returns
            AppResult.Failure(com.techullurgy.notemyshow.core.result.AppError.Validation("Incorrect", mapOf("code" to "Incorrect code")))
        themed { VerifyOtpScreen(Fixtures.emailChallenge, "asha@example.com", {}, verifyVm(Fixtures.emailChallenge)) }

        // A complete code submits by itself; no tap needed.
        onNode(hasSetTextAction()).performTextReplacement("000000")
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("Incorrect code")).fetchSemanticsNodes().isNotEmpty() }
        // The code is cleared for another try, so verifying is disabled again.
        onNodeWithText("Verify e-mail").assertIsNotEnabled()
    }

    @Test
    fun correctCodeSignsIn() = runComposeUiTest {
        val store = FakeSessionStore()
        everySuspend { repository.verifyOtp(any(), any()) } returns AppResult.Success(TestData.session)
        val vm = VerifyOtpViewModel(Fixtures.emailChallenge, "asha@example.com", VerifyOtpUseCase(repository, store), ResendOtpUseCase(repository))
        themed { VerifyOtpScreen(Fixtures.emailChallenge, "asha@example.com", {}, vm) }

        onNode(hasSetTextAction()).performTextReplacement("123456")
        waitUntil(timeoutMillis = 5_000) { store.session.value != null }
        assertEquals(TestData.session, store.session.value)
    }
}
