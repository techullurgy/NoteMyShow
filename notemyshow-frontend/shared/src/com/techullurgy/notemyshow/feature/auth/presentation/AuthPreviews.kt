package com.techullurgy.notemyshow.feature.auth.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.techullurgy.notemyshow.core.designsystem.preview.CaseProvider
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentCase
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewCase
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenCase
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.Sample
import com.techullurgy.notemyshow.core.designsystem.preview.named
import com.techullurgy.notemyshow.core.designsystem.preview.sample
import com.techullurgy.notemyshow.feature.auth.presentation.components.BrandMark
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginContent
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginState
import com.techullurgy.notemyshow.feature.auth.presentation.phone.PhoneLoginContent
import com.techullurgy.notemyshow.feature.auth.presentation.phone.PhoneLoginState
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterContent
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterState
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpContent
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpState

internal class BrandMarkCases : CaseProvider<Sample>("Brand mark" sample { BrandMark() })

@ComponentPreviews
@Composable
private fun BrandMarkPreview(@PreviewParameter(BrandMarkCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

// --- Login ---

internal class LoginCases : CaseProvider<LoginState>(
    "Empty" named LoginState(),
    "Filled" named LoginState(email = "asha@example.com", password = "secret123"),
    "Field errors" named LoginState(
        email = "asha@",
        fieldErrors = mapOf("email" to "Enter a valid e-mail", "password" to "Password is required"),
    ),
    "Wrong credentials" named LoginState(email = "asha@example.com", password = "secret123", message = "Invalid e-mail or password"),
    "Signing in" named LoginState(email = "asha@example.com", password = "secret123", loading = true),
)

@ScreenPreviews
@Composable
private fun LoginPreview(@PreviewParameter(LoginCases::class) case: PreviewCase<LoginState>) =
    ScreenCase(case) { LoginContent(case.value, {}, {}, {}) }

// --- Phone login ---

internal class PhoneLoginCases : CaseProvider<PhoneLoginState>(
    "Empty" named PhoneLoginState(),
    "Filled" named PhoneLoginState(phone = "98765 43210"),
    "Invalid number" named PhoneLoginState(phone = "12345", error = "Enter a valid 10-digit mobile number"),
    "Sending code" named PhoneLoginState(phone = "98765 43210", loading = true),
)

@ScreenPreviews
@Composable
private fun PhoneLoginPreview(@PreviewParameter(PhoneLoginCases::class) case: PreviewCase<PhoneLoginState>) =
    ScreenCase(case) { PhoneLoginContent(case.value, {}, {}) }

// --- Register ---

private val filledRegister = RegisterState("Asha Raman", "asha@example.com", "9876543210", "secret123")

internal class RegisterCases : CaseProvider<RegisterState>(
    "Empty" named RegisterState(),
    "Filled" named filledRegister,
    "Field errors" named RegisterState(
        name = "A",
        email = "asha@example",
        phone = "98765",
        password = "123",
        fieldErrors = mapOf(
            "name" to "Enter your full name",
            "email" to "Enter a valid e-mail",
            "phone" to "Enter a valid 10-digit mobile number",
            "password" to "Use at least 8 characters",
        ),
    ),
    "E-mail taken" named filledRegister.copy(message = "This e-mail is already registered"),
    "Creating account" named filledRegister.copy(loading = true),
)

@ScreenPreviews
@Composable
private fun RegisterPreview(@PreviewParameter(RegisterCases::class) case: PreviewCase<RegisterState>) =
    ScreenCase(case) { RegisterContent(case.value, {}, {}) }

// --- Verify OTP ---

internal class VerifyOtpCases : CaseProvider<VerifyOtpState>(
    "E-mail, waiting to resend" named VerifyOtpState(PreviewData.emailChallenge, resendInSeconds = 24),
    "E-mail, code typed" named VerifyOtpState(PreviewData.emailChallenge, code = "4821", resendInSeconds = 24),
    "E-mail, code complete" named VerifyOtpState(PreviewData.emailChallenge, code = "482193", resendInSeconds = 24),
    "Phone, can resend" named VerifyOtpState(PreviewData.smsChallenge, resendInSeconds = 0),
    "Wrong code" named VerifyOtpState(PreviewData.smsChallenge, code = "482193", error = "Incorrect code. 2 attempts left.", resendInSeconds = 0),
    "Verifying" named VerifyOtpState(PreviewData.smsChallenge, code = "482193", verifying = true, resendInSeconds = 12),
)

@ScreenPreviews
@Composable
private fun VerifyOtpPreview(@PreviewParameter(VerifyOtpCases::class) case: PreviewCase<VerifyOtpState>) =
    ScreenCase(case) { VerifyOtpContent(case.value, {}, {}) }
