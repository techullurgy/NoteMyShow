package com.techullurgy.notemyshow.feature.auth.presentation.verify

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextButton
import com.techullurgy.notemyshow.core.designsystem.molecules.OtpInput
import com.techullurgy.notemyshow.feature.auth.presentation.components.AuthTemplate
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Shared by phone OTP login and e-mail verification. */
@Composable
fun VerifyOtpScreen(
    challenge: OtpChallenge,
    destination: String,
    onBack: () -> Unit,
    viewModel: VerifyOtpViewModel = koinViewModel(key = challenge.challengeId) { parametersOf(challenge, destination) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    VerifyOtpContent(state, viewModel::onAction, onBack)
}

@Composable
internal fun VerifyOtpContent(state: VerifyOtpState, onAction: (VerifyOtpAction) -> Unit, onBack: () -> Unit) {
    AuthTemplate(
        eyebrow = if (state.isEmail) "E-mail verification" else "OTP verification",
        title = "Enter the code",
        subtitle = "Sent to ${state.challenge.maskedDestination}. It expires in ${state.challenge.expiresInSeconds / 60} minutes.",
        onBack = onBack,
    ) {
        OtpInput(
            code = state.code,
            length = state.challenge.codeLength,
            onCodeChange = { onAction(VerifyOtpAction.CodeChanged(it)) },
            isError = state.error != null,
        )
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
        NmsButton(
            text = if (state.isEmail) "Verify e-mail" else "Verify & continue",
            onClick = { onAction(VerifyOtpAction.Verify) },
            modifier = Modifier.fillMaxWidth(),
            loading = state.verifying,
            enabled = state.code.length == state.challenge.codeLength,
        )
        AnimatedContent(state.canResend, label = "resend") { canResend ->
            if (canResend) {
                NmsTextButton("Resend code", { onAction(VerifyOtpAction.Resend) }, Modifier.fillMaxWidth())
            } else {
                Text(
                    "Resend available in ${state.resendInSeconds}s",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
