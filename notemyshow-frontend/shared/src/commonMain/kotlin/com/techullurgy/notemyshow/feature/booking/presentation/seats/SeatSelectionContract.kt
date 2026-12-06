package com.techullurgy.notemyshow.feature.booking.presentation.seats

import com.techullurgy.notemyshow.common.core.BookingPricing
import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.dto.PriceBreakdownDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.core.result.Async

data class SeatSelectionState(
    val movieTitle: String,
    val theatreName: String,
    val layout: Async<ShowSeatLayoutDto> = Async.Loading,
    val quantity: Int = DEFAULT_QUANTITY,
    val askQuantity: Boolean = true,
    /** Selection in tap order, so lowering the quantity keeps the earliest picks. */
    val selected: List<String> = emptyList(),
    val submitting: Boolean = false,
    val message: String? = null,
) {
    private val loaded: ShowSeatLayoutDto? get() = (layout as? Async.Success)?.data

    val maxQuantity: Int get() = (loaded?.maxSelectableSeats ?: SeatLayoutRules.MAX_SEATS_PER_BOOKING).coerceAtLeast(1)

    val price: PriceBreakdownDto?
        get() = loaded?.takeIf { selected.isNotEmpty() }?.let {
            val tickets = SeatLayoutRules.priceOf(selected, it.layout.layout, it.layout.sections)
            BookingPricing.breakdown(tickets, selected.size, it.show.currency)
        }

    val canProceed: Boolean get() = selected.size == quantity && !submitting

    companion object {
        const val DEFAULT_QUANTITY = 2
    }
}

sealed interface SeatSelectionAction {
    data class QuantityChosen(val quantity: Int) : SeatSelectionAction
    data object EditQuantity : SeatSelectionAction
    data object DismissQuantity : SeatSelectionAction
    data class SeatTapped(val seat: SeatLayoutCell.Seat) : SeatSelectionAction
    data object Proceed : SeatSelectionAction
    data object Retry : SeatSelectionAction
    data object MessageShown : SeatSelectionAction
}

sealed interface SeatSelectionEvent {
    data class OpenCheckout(val bookingId: String) : SeatSelectionEvent
}
