package com.techullurgy.notemyshow.feature.auth.presentation.register

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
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
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextField
import com.techullurgy.notemyshow.core.mvi.CollectEvents
import com.techullurgy.notemyshow.feature.auth.presentation.components.AuthTemplate
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onVerify: (OtpChallenge, String) -> Unit,
    viewModel: RegisterViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEvents(viewModel.events) { event ->
        when (event) {
            is RegisterEvent.VerifyEmail -> onVerify(event.challenge, event.email)
        }
    }
    RegisterContent(state, viewModel::onAction, onBack)
}

@Composable
internal fun RegisterContent(state: RegisterState, onAction: (RegisterAction) -> Unit, onBack: () -> Unit) {
    AuthTemplate(
        eyebrow = "Join NoteMyShow",
        title = "Create your account",
        subtitle = "We'll send a code to verify your e-mail.",
        onBack = onBack,
    ) {
        val field = { f: RegisterField -> { value: String -> onAction(RegisterAction.Field(f, value)) } }
        NmsTextField(state.name, field(RegisterField.Name), "Full name", Modifier.fillMaxWidth(), Icons.Filled.Person, state.fieldErrors["name"])
        NmsTextField(state.email, field(RegisterField.Email), "E-mail", Modifier.fillMaxWidth(), Icons.Filled.Email, state.fieldErrors["email"], KeyboardType.Email)
        NmsTextField(state.phone, field(RegisterField.Phone), "Mobile number", Modifier.fillMaxWidth(), Icons.Filled.Phone, state.fieldErrors["phone"], KeyboardType.Phone)
        NmsTextField(
            state.password, field(RegisterField.Password), "Password", Modifier.fillMaxWidth(),
            error = state.fieldErrors["password"], keyboardType = KeyboardType.Password, imeAction = ImeAction.Done,
            onImeAction = { onAction(RegisterAction.Submit) }, isPassword = true,
        )
        AnimatedVisibility(state.message != null) {
            Text(state.message.orEmpty(), color = MaterialTheme.colorScheme.error)
        }
        NmsButton("Create account", { onAction(RegisterAction.Submit) }, Modifier.fillMaxWidth(), loading = state.loading)
    }
}
