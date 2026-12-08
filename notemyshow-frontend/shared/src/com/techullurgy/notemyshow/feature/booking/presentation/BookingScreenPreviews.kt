package com.techullurgy.notemyshow.feature.booking.presentation

import androidx.compose.runtime.Composable
import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewTheme
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenPreviews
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

private val seats = SeatSelectionState(movie, theatre, Async.Success(PreviewData.seatLayout), quantity = 2, askQuantity = false)

@ScreenPreviews
@Composable
private fun SeatSelectionPreview() = PreviewTheme { SeatSelectionContent(seats, {}, {}) }

@ScreenPreviews
@Composable
private fun SeatSelectionPartialPreview() = PreviewTheme {
    SeatSelectionContent(seats.copy(selected = previewFreeSeats.take(1)), {}, {})
}

@ScreenPreviews
@Composable
private fun SeatSelectionReadyPreview() = PreviewTheme {
    SeatSelectionContent(seats.copy(selected = previewFreeSeats.take(2)), {}, {})
}

@ScreenPreviews
@Composable
private fun SeatSelectionSeatsTakenPreview() = PreviewTheme {
    SeatSelectionContent(seats.copy(message = "Those seats were just taken. Pick others."), {}, {})
}

@ScreenPreviews
@Composable
private fun SeatSelectionLoadingPreview() = PreviewTheme { SeatSelectionContent(SeatSelectionState(movie, theatre), {}, {}) }

@ScreenPreviews
@Composable
private fun SeatSelectionErrorPreview() = PreviewTheme {
    SeatSelectionContent(SeatSelectionState(movie, theatre, Async.Failure(AppError.Network), askQuantity = false), {}, {})
}

// --- Checkout ---

private val checkout = CheckoutState(movie, theatre, Async.Success(PreviewData.booking()), PreviewData.show, secondsLeft = 412)

@ScreenPreviews
@Composable
private fun CheckoutPreview() = PreviewTheme { CheckoutContent(checkout, {}, {}) }

@ScreenPreviews
@Composable
private fun CheckoutHoldEndingPreview() = PreviewTheme { CheckoutContent(checkout.copy(secondsLeft = 42), {}, {}) }

@ScreenPreviews
@Composable
private fun CheckoutConfirmingPreview() = PreviewTheme {
    CheckoutContent(checkout.copy(confirming = true, message = "Payment received. Confirming your seats…"), {}, {})
}

@ScreenPreviews
@Composable
private fun CheckoutDeclinedPreview() = PreviewTheme {
    CheckoutContent(checkout.copy(message = "Card declined. You can try again while your seats are held."), {}, {})
}

@ScreenPreviews
@Composable
private fun CheckoutLoadingPreview() = PreviewTheme { CheckoutContent(CheckoutState(movie, theatre), {}, {}) }

@ScreenPreviews
@Composable
private fun CheckoutErrorPreview() = PreviewTheme {
    CheckoutContent(CheckoutState(movie, theatre, Async.Failure(AppError.Network)), {}, {})
}

// --- Payment result ---

private fun result(status: BookingStatus) =
    PaymentResultState(movie, theatre, Async.Success(PreviewData.booking(status)), PreviewData.show)

@ScreenPreviews
@Composable
private fun PaymentConfirmedPreview() = PreviewTheme { PaymentResultContent(result(BookingStatus.CONFIRMED), {}, {}, {}) }

@ScreenPreviews
@Composable
private fun PaymentFailedPreview() = PreviewTheme { PaymentResultContent(result(BookingStatus.FAILED), {}, {}, {}) }

@ScreenPreviews
@Composable
private fun PaymentExpiredPreview() = PreviewTheme { PaymentResultContent(result(BookingStatus.EXPIRED), {}, {}, {}) }

@ScreenPreviews
@Composable
private fun PaymentResultLoadingPreview() = PreviewTheme { PaymentResultContent(PaymentResultState(movie, theatre), {}, {}, {}) }

@ScreenPreviews
@Composable
private fun PaymentResultErrorPreview() = PreviewTheme {
    PaymentResultContent(PaymentResultState(movie, theatre, Async.Failure(AppError.Network)), {}, {}, {})
}
