package com.techullurgy.notemyshow.feature.booking.presentation.seats

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.toAsync
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.booking.domain.BookingSession
import com.techullurgy.notemyshow.feature.booking.domain.CreateBookingUseCase
import com.techullurgy.notemyshow.feature.booking.domain.SeatSelectionPolicy
import kotlinx.coroutines.launch

class SeatSelectionViewModel(
    private val session: BookingSession,
    private val policy: SeatSelectionPolicy,
    private val createBooking: CreateBookingUseCase,
) : MviViewModel<SeatSelectionState, SeatSelectionAction, SeatSelectionEvent>(
    SeatSelectionState(movieTitle = session.movieTitle, theatreName = session.theatreName),
) {

    init {
        load()
    }

    override fun onAction(action: SeatSelectionAction) {
        when (action) {
            is SeatSelectionAction.QuantityChosen -> setState {
                val q = action.quantity.coerceIn(1, maxQuantity)
                copy(quantity = q, askQuantity = false, selected = policy.onQuantityChanged(selected, q).toList())
            }
            SeatSelectionAction.EditQuantity -> setState { copy(askQuantity = true) }
            SeatSelectionAction.DismissQuantity -> setState { copy(askQuantity = false) }
            is SeatSelectionAction.SeatTapped -> onSeatTapped(action)
            SeatSelectionAction.Proceed -> proceed()
            SeatSelectionAction.Retry -> load()
            SeatSelectionAction.MessageShown -> setState { copy(message = null) }
        }
    }

    private fun onSeatTapped(action: SeatSelectionAction.SeatTapped) {
        val layout = (currentState.layout as? Async.Success)?.data ?: return
        setState {
            val next = policy.onSeatTapped(layout.layout.layout, selected.toSet(), quantity, action.seat)
            // Keep tap order: survivors first, then newly added seats.
            copy(selected = selected.filter { it in next } + next.filterNot { it in selected }.sorted())
        }
    }

    private fun load(keepSelection: Boolean = false) {
        if (!keepSelection) setState { copy(layout = Async.Loading) }
        viewModelScope.launch {
            val result = session.refreshLayout()
            setState { copy(layout = result.toAsync()) }
        }
    }

    private fun proceed() {
        if (!currentState.canProceed) return
        setState { copy(submitting = true) }
        viewModelScope.launch {
            when (val result = createBooking(session.showId, currentState.selected)) {
                is AppResult.Success -> {
                    session.onBooking(result.value)
                    setState { copy(submitting = false) }
                    sendEvent(SeatSelectionEvent.OpenCheckout(result.value.id))
                }
                is AppResult.Failure -> {
                    val error = result.error
                    if (error is AppError.SeatsUnavailable) {
                        setState {
                            copy(
                                submitting = false,
                                selected = selected - error.seats.toSet(),
                                message = "Seats ${error.seats.joinToString()} were just taken. Please pick again.",
                            )
                        }
                        load(keepSelection = true)
                    } else {
                        setState { copy(submitting = false, message = error.userMessage()) }
                    }
                }
            }
        }
    }
}
