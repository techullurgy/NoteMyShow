package com.techullurgy.notemyshow.feature.booking.presentation.checkout

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.core.format.AppClock
import com.techullurgy.notemyshow.core.format.Formatters
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.dataOrNull
import com.techullurgy.notemyshow.core.result.getOrNull
import com.techullurgy.notemyshow.core.result.toAsync
import com.techullurgy.notemyshow.feature.booking.domain.AwaitBookingConfirmationUseCase
import com.techullurgy.notemyshow.feature.booking.domain.BookingSession
import com.techullurgy.notemyshow.feature.booking.domain.CancelBookingUseCase
import com.techullurgy.notemyshow.feature.booking.domain.GetBookingUseCase
import com.techullurgy.notemyshow.feature.booking.domain.PaymentOutcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CheckoutViewModel(
    private val bookingId: String,
    private val session: BookingSession,
    private val getBooking: GetBookingUseCase,
    private val awaitConfirmation: AwaitBookingConfirmationUseCase,
    private val cancelBooking: CancelBookingUseCase,
    private val clock: AppClock,
) : MviViewModel<CheckoutState, CheckoutAction, CheckoutEvent>(
    CheckoutState(movieTitle = session.movieTitle, theatreName = session.theatreName),
) {
    private var countdown: Job? = null

    init {
        load()
    }

    override fun onAction(action: CheckoutAction) {
        when (action) {
            CheckoutAction.Pay -> pay()
            is CheckoutAction.PaymentFinished -> onPaymentFinished(action.outcome)
            CheckoutAction.Retry -> load()
            CheckoutAction.Leave -> leave()
        }
    }

    private fun load() {
        viewModelScope.launch {
            val cached = session.booking.value?.takeIf { it.id == bookingId }
            val result = cached?.let { AppResult.Success(it) } ?: getBooking(bookingId)
            val show = session.layoutOrLoad().getOrNull()?.show
            setState { copy(booking = result.toAsync(), show = show) }
            val booking = result.getOrNull() ?: return@launch
            // A booking that is already settled has no hold to count down (and must never be cancelled).
            if (booking.status == BookingStatus.PENDING_PAYMENT) startCountdown(booking)
            else sendEvent(CheckoutEvent.ShowResult(bookingId))
        }
    }

    private fun startCountdown(booking: BookingDto) {
        countdown?.cancel()
        countdown = viewModelScope.launch {
            while (true) {
                val left = (booking.holdExpiresAt - clock.now()).inWholeSeconds.coerceAtLeast(0)
                setState { copy(secondsLeft = left) }
                if (left == 0L) break
                delay(1_000)
            }
            if (!currentState.busy) {
                cancelBooking(bookingId)
                sendEvent(CheckoutEvent.ShowResult(bookingId))
            }
        }
    }

    private fun leave() {
        if (currentState.busy) return
        countdown?.cancel()
        viewModelScope.launch {
            cancelBooking(bookingId)
            sendEvent(CheckoutEvent.Exit)
        }
    }

    private fun pay() {
        val booking = currentState.booking.dataOrNull ?: return
        val payment = booking.payment
        if (currentState.busy) return
        if (payment == null) {
            setState { copy(message = "Payment could not be started. Please try again.") }
            return
        }
        setState { copy(paying = true, message = null) }
        sendEvent(CheckoutEvent.LaunchPayment(payment, Formatters.money(booking.price.totalMinor, booking.price.currency)))
    }

    private fun onPaymentFinished(outcome: PaymentOutcome) {
        when (outcome) {
            PaymentOutcome.Cancelled -> setState { copy(paying = false, message = "Payment cancelled. Your seats are held until the timer ends.") }
            is PaymentOutcome.Failed, PaymentOutcome.Completed -> confirm()
        }
    }

    /** Both success and failure are final only once the server (webhook) says so. */
    private fun confirm() {
        setState { copy(paying = false, confirming = true) }
        viewModelScope.launch {
            val result = awaitConfirmation(bookingId)
            result.getOrNull()?.let(session::onBooking)
            val status = result.getOrNull()?.status
            if (status == BookingStatus.PENDING_PAYMENT) {
                setState { copy(confirming = false, message = "Still waiting for the bank. You can try paying again.") }
            } else {
                countdown?.cancel()
                setState { copy(confirming = false) }
                sendEvent(CheckoutEvent.ShowResult(bookingId))
            }
        }
    }
}
