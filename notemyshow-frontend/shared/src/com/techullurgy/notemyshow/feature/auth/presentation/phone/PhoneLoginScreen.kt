package com.techullurgy.notemyshow.feature.auth.presentation.phone

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextField
import com.techullurgy.notemyshow.core.mvi.CollectEvents
import com.techullurgy.notemyshow.feature.auth.presentation.components.AuthTemplate
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PhoneLoginScreen(
    onBack: () -> Unit,
    onCodeSent: (OtpChallenge, String) -> Unit,
    viewModel: PhoneLoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEvents(viewModel.events) { event ->
        when (event) {
            is PhoneLoginEvent.CodeSent -> onCodeSent(event.challenge, event.phone)
        }
    }
    PhoneLoginContent(state, viewModel::onAction, onBack)
}

@Composable
internal fun PhoneLoginContent(state: PhoneLoginState, onAction: (PhoneLoginAction) -> Unit, onBack: () -> Unit) {
    AuthTemplate("Quick sign in", "Log in with your mobile", "We'll text you a one-time password.", onBack) {
        NmsTextField(
            value = state.phone,
            onValueChange = { onAction(PhoneLoginAction.PhoneChanged(it)) },
            label = "Mobile number",
            leadingIcon = Icons.Filled.Phone,
            error = state.error,
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done,
            onImeAction = { onAction(PhoneLoginAction.Submit) },
            modifier = Modifier.fillMaxWidth(),
        )
        NmsButton("Send OTP", { onAction(PhoneLoginAction.Submit) }, Modifier.fillMaxWidth(), loading = state.loading)
    }
}
