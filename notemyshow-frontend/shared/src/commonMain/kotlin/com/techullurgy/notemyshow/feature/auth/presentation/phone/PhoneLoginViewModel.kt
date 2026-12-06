package com.techullurgy.notemyshow.feature.auth.presentation.phone

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.auth.domain.RequestPhoneOtpUseCase
import kotlinx.coroutines.launch

data class PhoneLoginState(val phone: String = "", val error: String? = null, val loading: Boolean = false)

sealed interface PhoneLoginAction {
    data class PhoneChanged(val value: String) : PhoneLoginAction
    data object Submit : PhoneLoginAction
}

sealed interface PhoneLoginEvent {
    data class CodeSent(val challenge: OtpChallenge, val phone: String) : PhoneLoginEvent
}

class PhoneLoginViewModel(private val requestOtp: RequestPhoneOtpUseCase) :
    MviViewModel<PhoneLoginState, PhoneLoginAction, PhoneLoginEvent>(PhoneLoginState()) {

    override fun onAction(action: PhoneLoginAction) {
        when (action) {
            is PhoneLoginAction.PhoneChanged -> setState { copy(phone = action.value.take(13), error = null) }
            PhoneLoginAction.Submit -> submit()
        }
    }

    private fun submit() {
        if (currentState.loading) return
        setState { copy(loading = true) }
        viewModelScope.launch {
            when (val result = requestOtp(currentState.phone)) {
                is AppResult.Success -> {
                    setState { copy(loading = false) }
                    sendEvent(PhoneLoginEvent.CodeSent(result.value, currentState.phone))
                }
                is AppResult.Failure -> setState {
                    val e = result.error
                    copy(loading = false, error = if (e is AppError.Validation) e.fields.values.firstOrNull() ?: e.message else e.userMessage())
                }
            }
        }
    }
}
