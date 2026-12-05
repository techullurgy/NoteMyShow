package com.techullurgy.notemyshow.feature.auth.presentation.verify

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.auth.domain.ResendOtpUseCase
import com.techullurgy.notemyshow.feature.auth.domain.VerifyOtpUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class VerifyOtpState(
    val challenge: OtpChallenge,
    val code: String = "",
    val error: String? = null,
    val verifying: Boolean = false,
    val resendInSeconds: Long = challenge.resendAfterSeconds,
) {
    val isEmail: Boolean get() = challenge.channel == OtpChannel.EMAIL
    val canResend: Boolean get() = resendInSeconds <= 0 && !verifying
}

sealed interface VerifyOtpAction {
    data class CodeChanged(val value: String) : VerifyOtpAction
    data object Verify : VerifyOtpAction
    data object Resend : VerifyOtpAction
}

/** No events: a successful verification stores the session and the root graph switches itself. */
class VerifyOtpViewModel(
    challenge: OtpChallenge,
    private val destination: String,
    private val verifyOtp: VerifyOtpUseCase,
    private val resendOtp: ResendOtpUseCase,
) : MviViewModel<VerifyOtpState, VerifyOtpAction, Nothing>(VerifyOtpState(challenge)) {

    private var countdown: Job? = null

    init {
        startCountdown()
    }

    override fun onAction(action: VerifyOtpAction) {
        when (action) {
            is VerifyOtpAction.CodeChanged -> {
                setState { copy(code = action.value, error = null) }
                if (action.value.length == currentState.challenge.codeLength) verify()
            }
            VerifyOtpAction.Verify -> verify()
            VerifyOtpAction.Resend -> resend()
        }
    }

    private fun verify() {
        if (currentState.verifying) return
        setState { copy(verifying = true) }
        viewModelScope.launch {
            val result = verifyOtp(currentState.challenge, currentState.code)
            setState { copy(verifying = false) }
            if (result is AppResult.Failure) {
                val e = result.error
                setState { copy(code = "", error = if (e is AppError.Validation) e.fields.values.firstOrNull() ?: e.message else e.userMessage()) }
            }
        }
    }

    private fun resend() {
        if (!currentState.canResend) return
        viewModelScope.launch {
            when (val result = resendOtp(currentState.challenge, destination)) {
                is AppResult.Success -> {
                    setState { copy(challenge = result.value, code = "", error = null, resendInSeconds = result.value.resendAfterSeconds) }
                    startCountdown()
                }
                is AppResult.Failure -> setState { copy(error = result.error.userMessage()) }
            }
        }
    }

    private fun startCountdown() {
        countdown?.cancel()
        countdown = viewModelScope.launch {
            while (currentState.resendInSeconds > 0) {
                delay(1_000)
                setState { copy(resendInSeconds = resendInSeconds - 1) }
            }
        }
    }
}
