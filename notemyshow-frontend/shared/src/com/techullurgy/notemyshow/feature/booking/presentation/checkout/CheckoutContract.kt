package com.techullurgy.notemyshow.feature.booking.presentation.checkout

import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.booking.domain.PaymentOutcome

data class CheckoutState(
    val movieTitle: String,
    val theatreName: String,
    val booking: Async<BookingDto> = Async.Loading,
    val show: ShowDto? = null,
    val secondsLeft: Long = 0,
    val paying: Boolean = false,
    val confirming: Boolean = false,
    val message: String? = null,
) {
    val busy: Boolean get() = paying || confirming
}

sealed interface CheckoutAction {
    data object Pay : CheckoutAction
    data class PaymentFinished(val outcome: PaymentOutcome) : CheckoutAction
    data object Retry : CheckoutAction
    /** Leaving checkout releases the held seats. */
    data object Leave : CheckoutAction
}

sealed interface CheckoutEvent {
    /** The screen owns the window-bound payment UI; the ViewModel only asks for it. */
    data class LaunchPayment(val payment: PaymentInitDto, val amountLabel: String) : CheckoutEvent
    data class ShowResult(val bookingId: String) : CheckoutEvent
    data object Exit : CheckoutEvent
}
