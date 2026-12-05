package com.techullurgy.notemyshow.feature.booking.presentation.result

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.getOrNull
import com.techullurgy.notemyshow.core.result.toAsync
import com.techullurgy.notemyshow.feature.booking.domain.BookingSession
import com.techullurgy.notemyshow.feature.booking.domain.GetBookingUseCase
import kotlinx.coroutines.launch

data class PaymentResultState(
    val movieTitle: String,
    val theatreName: String,
    val booking: Async<BookingDto> = Async.Loading,
    val show: ShowDto? = null,
) {
    val succeeded: Boolean get() = (booking as? Async.Success)?.data?.status == BookingStatus.CONFIRMED
}

sealed interface PaymentResultAction {
    data object Retry : PaymentResultAction
}

class PaymentResultViewModel(
    private val bookingId: String,
    private val session: BookingSession,
    private val getBooking: GetBookingUseCase,
) : MviViewModel<PaymentResultState, PaymentResultAction, Nothing>(
    PaymentResultState(session.movieTitle, session.theatreName),
) {
    init {
        load()
    }

    override fun onAction(action: PaymentResultAction) {
        when (action) {
            PaymentResultAction.Retry -> load()
        }
    }

    private fun load() {
        setState { copy(booking = Async.Loading) }
        viewModelScope.launch {
            val booking = getBooking(bookingId)
            val show = session.layoutOrLoad().getOrNull()?.show
            setState { copy(booking = booking.toAsync(), show = show) }
        }
    }
}
