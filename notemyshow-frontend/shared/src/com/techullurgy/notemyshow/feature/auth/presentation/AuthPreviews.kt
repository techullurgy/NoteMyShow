package com.techullurgy.notemyshow.feature.auth.presentation

import androidx.compose.runtime.Composable
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentPreview
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewTheme
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenPreviews
import com.techullurgy.notemyshow.feature.auth.presentation.components.BrandMark
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginContent
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginState
import com.techullurgy.notemyshow.feature.auth.presentation.phone.PhoneLoginContent
import com.techullurgy.notemyshow.feature.auth.presentation.phone.PhoneLoginState
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterContent
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterState
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpContent
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpState

@ComponentPreviews
@Composable
private fun BrandMarkPreview() = ComponentPreview { BrandMark() }

@ScreenPreviews
@Composable
private fun LoginPreview() = PreviewTheme { LoginContent(LoginState(), {}, {}, {}) }

@ScreenPreviews
@Composable
private fun LoginErrorsPreview() = PreviewTheme {
    LoginContent(
        LoginState(
            email = "asha@",
            password = "",
            fieldErrors = mapOf("email" to "Enter a valid e-mail", "password" to "Password is required"),
            message = "Invalid e-mail or password",
        ),
        {}, {}, {},
    )
}

@ScreenPreviews
@Composable
private fun LoginLoadingPreview() = PreviewTheme {
    LoginContent(LoginState(email = "asha@example.com", password = "secret123", loading = true), {}, {}, {})
}

@ScreenPreviews
@Composable
private fun PhoneLoginPreview() = PreviewTheme { PhoneLoginContent(PhoneLoginState(phone = "98765 43210"), {}, {}) }

@ScreenPreviews
@Composable
private fun PhoneLoginErrorPreview() = PreviewTheme {
    PhoneLoginContent(PhoneLoginState(phone = "12345", error = "Enter a valid 10-digit mobile number"), {}, {})
}

@ScreenPreviews
@Composable
private fun RegisterPreview() = PreviewTheme { RegisterContent(RegisterState(), {}, {}) }

@ScreenPreviews
@Composable
private fun RegisterErrorsPreview() = PreviewTheme {
    RegisterContent(
        RegisterState(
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
            message = "This e-mail is already registered",
        ),
        {}, {},
    )
}

@ScreenPreviews
@Composable
private fun VerifyEmailPreview() = PreviewTheme {
    VerifyOtpContent(VerifyOtpState(PreviewData.emailChallenge, code = "4821", resendInSeconds = 24), {}, {})
}

@ScreenPreviews
@Composable
private fun VerifyPhoneResendPreview() = PreviewTheme {
    VerifyOtpContent(VerifyOtpState(PreviewData.smsChallenge, resendInSeconds = 0), {}, {})
}

@ScreenPreviews
@Composable
private fun VerifyWrongCodePreview() = PreviewTheme {
    VerifyOtpContent(VerifyOtpState(PreviewData.smsChallenge, error = "Incorrect code. 2 attempts left.", resendInSeconds = 0), {}, {})
}
