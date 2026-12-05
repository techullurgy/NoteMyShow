package com.techullurgy.notemyshow.feature.auth.presentation.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsOutlinedButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextField
import com.techullurgy.notemyshow.core.mvi.CollectEvents
import com.techullurgy.notemyshow.feature.auth.presentation.components.AuthTemplate
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LoginScreen(
    onPhoneLogin: () -> Unit,
    onRegister: () -> Unit,
    onVerify: (OtpChallenge, String) -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEvents(viewModel.events) { event ->
        when (event) {
            is LoginEvent.VerifyEmail -> onVerify(event.challenge, event.email)
        }
    }
    LoginContent(state, viewModel::onAction, onPhoneLogin, onRegister)
}

@Composable
fun LoginContent(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    onPhoneLogin: () -> Unit,
    onRegister: () -> Unit,
) {
    AuthTemplate(eyebrow = "Welcome back", title = "Sign in to book", subtitle = "Your seats, tickets and offers in one place.") {
        NmsTextField(
            value = state.email,
            onValueChange = { onAction(LoginAction.EmailChanged(it)) },
            label = "E-mail",
            leadingIcon = Icons.Filled.Email,
            error = state.fieldErrors["email"],
            keyboardType = KeyboardType.Email,
            modifier = Modifier.fillMaxWidth(),
        )
        NmsTextField(
            value = state.password,
            onValueChange = { onAction(LoginAction.PasswordChanged(it)) },
            label = "Password",
            error = state.fieldErrors["password"],
            isPassword = true,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            onImeAction = { onAction(LoginAction.Submit) },
            modifier = Modifier.fillMaxWidth(),
        )
        AnimatedVisibility(state.message != null) {
            Text(state.message.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        NmsButton("Sign in", { onAction(LoginAction.Submit) }, Modifier.fillMaxWidth(), loading = state.loading)
        NmsOutlinedButton("Continue with mobile OTP", onPhoneLogin, Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Phone)
        NmsTextButton("New here? Create an account", onRegister, Modifier.fillMaxWidth())
    }
}
