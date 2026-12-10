package com.techullurgy.notemyshow.feature.booking.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.common.sample.SampleSeatLayouts
import com.techullurgy.notemyshow.core.designsystem.preview.CaseProvider
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewCase
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenCase
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.named
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutContent
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutState
import com.techullurgy.notemyshow.feature.booking.presentation.result.PaymentResultContent
import com.techullurgy.notemyshow.feature.booking.presentation.result.PaymentResultState
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionContent
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionState

/** Free seats of the sample hall, so a preview selection is always a valid one. */
internal val previewFreeSeats: List<String> = SeatLayoutRules.seats(PreviewData.seatLayout.layout.layout)
    .filter { it.state == SeatState.Available }
    .map(SeatLayoutCell.Seat::name)

private val movie = PreviewData.movie.title
private val theatre = PreviewData.theatre.name

// --- Seat selection ---

private fun hall(template: SampleSeatLayouts.Template) = ShowSeatLayoutDto(
    show = PreviewData.show,
    maxSelectableSeats = 10,
    layout = SeatLayoutResponse(template.rows, template.cols, SampleSeatLayouts.occupancy(template.cells, seed = 7, ratio = 0.3f), template.sections),
)

private fun freeSeats(layout: ShowSeatLayoutDto) =
    SeatLayoutRules.seats(layout.layout.layout).filter { it.state == SeatState.Available }.map(SeatLayoutCell.Seat::name)

private val lounge = SeatSelectionState(movie, theatre, Async.Success(PreviewData.seatLayout), quantity = 2, askQuantity = false)
private val grand = hall(SampleSeatLayouts.grand)
private val curved = hall(SampleSeatLayouts.curved)

internal class SeatSelectionCases : CaseProvider<SeatSelectionState>(
    "Choosing the number of seats" named lounge.copy(askQuantity = true),
    "Nothing selected" named lounge,
    "One of two selected" named lounge.copy(selected = previewFreeSeats.take(1)),
    "Ready to continue" named lounge.copy(selected = previewFreeSeats.take(2)),
    "Ten seats" named lounge.copy(quantity = 10, selected = previewFreeSeats.take(10)),
    "Placing the hold" named lounge.copy(selected = previewFreeSeats.take(2), submitting = true),
    "Seats were just taken" named lounge.copy(message = "Those seats were just taken. Pick others."),
    "Grand hall" named lounge.copy(layout = Async.Success(grand), selected = freeSeats(grand).take(2)),
    "Curved hall" named lounge.copy(layout = Async.Success(curved), selected = freeSeats(curved).take(2)),
    "Loading" named SeatSelectionState(movie, theatre),
    "Error" named SeatSelectionState(movie, theatre, Async.Failure(AppError.Network), askQuantity = false),
)

@ScreenPreviews
@Composable
private fun SeatSelectionPreview(@PreviewParameter(SeatSelectionCases::class) case: PreviewCase<SeatSelectionState>) =
    ScreenCase(case) { SeatSelectionContent(case.value, {}, {}) }

// --- Checkout ---

private val checkout = CheckoutState(movie, theatre, Async.Success(PreviewData.booking()), PreviewData.show, secondsLeft = 412)

internal class CheckoutCases : CaseProvider<CheckoutState>(
    "Ready to pay" named checkout,
    "One seat" named checkout.copy(booking = Async.Success(PreviewData.booking(seats = listOf("C5")))),
    "Hold ending" named checkout.copy(secondsLeft = 42),
    "Hold expired" named checkout.copy(secondsLeft = 0),
    "Paying" named checkout.copy(paying = true),
    "Confirming seats" named checkout.copy(confirming = true, message = "Payment received. Confirming your seats…"),
    "Card declined" named checkout.copy(message = "Card declined. You can try again while your seats are held."),
    "Loading" named CheckoutState(movie, theatre),
    "Error" named CheckoutState(movie, theatre, Async.Failure(AppError.Network)),
)

@ScreenPreviews
@Composable
private fun CheckoutPreview(@PreviewParameter(CheckoutCases::class) case: PreviewCase<CheckoutState>) =
    ScreenCase(case) { CheckoutContent(case.value, {}, {}) }

// --- Payment result ---

private fun result(status: BookingStatus, seats: List<String> = listOf("C5", "C6")) =
    PaymentResultState(movie, theatre, Async.Success(PreviewData.booking(status, seats)), PreviewData.show)

internal class PaymentResultCases : CaseProvider<PaymentResultState>(
    "Confirmed" named result(BookingStatus.CONFIRMED),
    "Confirmed, many seats" named result(BookingStatus.CONFIRMED, previewFreeSeats.take(6)),
    "Payment failed" named result(BookingStatus.FAILED),
    "Hold expired" named result(BookingStatus.EXPIRED),
    "Cancelled" named result(BookingStatus.CANCELLED),
    "Still pending" named result(BookingStatus.PENDING_PAYMENT),
    "Loading" named PaymentResultState(movie, theatre),
    "Error" named PaymentResultState(movie, theatre, Async.Failure(AppError.Network)),
)

@ScreenPreviews
@Composable
private fun PaymentResultPreview(@PreviewParameter(PaymentResultCases::class) case: PreviewCase<PaymentResultState>) =
    ScreenCase(case) { PaymentResultContent(case.value, {}, {}, {}) }
