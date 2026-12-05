package com.techullurgy.notemyshow.feature.auth.presentation.login

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.auth.domain.AuthOutcome
import com.techullurgy.notemyshow.feature.auth.domain.LoginUseCase
import kotlinx.coroutines.launch

data class LoginState(
    val email: String = "",
    val password: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val loading: Boolean = false,
    val message: String? = null,
)

sealed interface LoginAction {
    data class EmailChanged(val value: String) : LoginAction
    data class PasswordChanged(val value: String) : LoginAction
    data object Submit : LoginAction
}

sealed interface LoginEvent {
    data class VerifyEmail(val challenge: OtpChallenge, val email: String) : LoginEvent
}

class LoginViewModel(private val login: LoginUseCase) : MviViewModel<LoginState, LoginAction, LoginEvent>(LoginState()) {

    override fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.EmailChanged -> setState { copy(email = action.value, fieldErrors = fieldErrors - "email", message = null) }
            is LoginAction.PasswordChanged -> setState { copy(password = action.value, fieldErrors = fieldErrors - "password", message = null) }
            LoginAction.Submit -> submit()
        }
    }

    private fun submit() {
        if (currentState.loading) return
        setState { copy(loading = true, message = null) }
        viewModelScope.launch {
            val result = login(currentState.email, currentState.password)
            setState { copy(loading = false) }
            when (result) {
                is AppResult.Success -> (result.value as? AuthOutcome.NeedsVerification)?.let {
                    sendEvent(LoginEvent.VerifyEmail(it.challenge, currentState.email.trim()))
                }
                is AppResult.Failure -> setState { withError(result.error) }
            }
        }
    }

    private fun LoginState.withError(error: AppError) = when (error) {
        is AppError.Validation -> copy(fieldErrors = error.fields)
        else -> copy(message = error.userMessage())
    }
}
