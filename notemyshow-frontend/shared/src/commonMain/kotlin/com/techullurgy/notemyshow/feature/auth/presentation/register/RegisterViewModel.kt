package com.techullurgy.notemyshow.feature.auth.presentation.register

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.auth.domain.AuthOutcome
import com.techullurgy.notemyshow.feature.auth.domain.RegisterUseCase
import kotlinx.coroutines.launch

data class RegisterState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val loading: Boolean = false,
    val message: String? = null,
)

sealed interface RegisterAction {
    data class Field(val field: RegisterField, val value: String) : RegisterAction
    data object Submit : RegisterAction
}

enum class RegisterField(val key: String) { Name("name"), Email("email"), Phone("phone"), Password("password") }

sealed interface RegisterEvent {
    data class VerifyEmail(val challenge: OtpChallenge, val email: String) : RegisterEvent
}

class RegisterViewModel(private val register: RegisterUseCase) :
    MviViewModel<RegisterState, RegisterAction, RegisterEvent>(RegisterState()) {

    override fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.Field -> setState {
                val cleared = copy(fieldErrors = fieldErrors - action.field.key, message = null)
                when (action.field) {
                    RegisterField.Name -> cleared.copy(name = action.value)
                    RegisterField.Email -> cleared.copy(email = action.value)
                    RegisterField.Phone -> cleared.copy(phone = action.value)
                    RegisterField.Password -> cleared.copy(password = action.value)
                }
            }
            RegisterAction.Submit -> submit()
        }
    }

    private fun submit() {
        if (currentState.loading) return
        setState { copy(loading = true, message = null) }
        viewModelScope.launch {
            val s = currentState
            val result = register(s.name, s.email, s.phone, s.password)
            setState { copy(loading = false) }
            when (result) {
                is AppResult.Success -> (result.value as? AuthOutcome.NeedsVerification)?.let {
                    sendEvent(RegisterEvent.VerifyEmail(it.challenge, s.email.trim()))
                }
                is AppResult.Failure -> setState {
                    val error = result.error
                    if (error is AppError.Validation) copy(fieldErrors = error.fields) else copy(message = error.userMessage())
                }
            }
        }
    }
}
