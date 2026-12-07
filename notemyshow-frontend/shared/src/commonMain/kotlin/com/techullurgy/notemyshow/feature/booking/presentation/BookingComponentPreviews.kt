package com.techullurgy.notemyshow.feature.booking.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentPreview
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewTheme
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutState
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.HoldTimer
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.TicketSummaryCard
import com.techullurgy.notemyshow.feature.booking.presentation.payment.TestPaymentSheetContent
import com.techullurgy.notemyshow.feature.booking.presentation.result.PaymentResultState
import com.techullurgy.notemyshow.feature.booking.presentation.result.TicketCard
import com.techullurgy.notemyshow.feature.booking.presentation.seats.QuantityPicker
import com.techullurgy.notemyshow.feature.booking.presentation.seats.RowLabel
import com.techullurgy.notemyshow.feature.booking.presentation.seats.ScreenIndicator
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatLegend
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SectionHeader
import com.techullurgy.notemyshow.feature.booking.presentation.seats.map.SeatCell
import com.techullurgy.notemyshow.feature.booking.presentation.seats.map.SeatMap
import com.techullurgy.notemyshow.feature.booking.presentation.seats.map.SeatMapMetrics
import com.techullurgy.notemyshow.feature.booking.presentation.seats.map.SeatMiniMap
import com.techullurgy.notemyshow.feature.booking.presentation.seats.map.rememberSeatMapState

private val hall = PreviewData.seatLayout.layout
private val picked = previewFreeSeats.take(2).toSet()

@ComponentPreviews
@Composable
private fun SeatCellPreview() = ComponentPreview {
    // Available, selected, sold and not available.
    val seat = SeatLayoutRules.seats(hall.layout).first()
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        SeatCell(seat.copy(state = SeatState.Available), selected = false, onClick = {}, modifier = Modifier.size(32.dp))
        SeatCell(seat.copy(state = SeatState.Available), selected = true, onClick = {}, modifier = Modifier.size(32.dp))
        SeatCell(seat.copy(state = SeatState.Booked), selected = false, onClick = {}, modifier = Modifier.size(32.dp))
        SeatCell(seat.copy(state = SeatState.NotAvailable), selected = false, onClick = {}, modifier = Modifier.size(32.dp))
    }
}

@ComponentPreviews
@Composable
private fun SeatDecorationsPreview() = ComponentPreview {
    hall.sections.forEach { SectionHeader(it, PreviewData.show.currency) }
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) { listOf("A", "B", "C").forEach { RowLabel(it) } }
    ScreenIndicator()
    SeatLegend(Modifier.fillMaxWidth())
}

@ComponentPreviews
@Composable
private fun SeatMapPreview() = PreviewTheme {
    SeatMap(
        rows = hall.rows,
        cols = hall.cols,
        cells = hall.layout,
        sections = hall.sections,
        selected = picked,
        onSeatClick = {},
        state = rememberSeatMapState("preview"),
        modifier = Modifier.fillMaxWidth().height(420.dp),
        sectionHeader = { SectionHeader(it, PreviewData.show.currency) },
        rowLabel = { RowLabel(it) },
    )
}

@ComponentPreviews
@Composable
private fun SeatMiniMapPreview() = ComponentPreview {
    val density = LocalDensity.current
    val metrics = remember(density) { SeatMapMetrics(hall.rows, hall.cols, hall.sections, density) }
    SeatMiniMap(metrics, SeatLayoutRules.seats(hall.layout), picked, rememberSeatMapState("mini-preview"))
}

@ComponentPreviews
@Composable
private fun QuantityPickerPreview() = PreviewTheme { QuantityPicker(quantity = 3, max = 10, onQuantityChange = {}, onConfirm = {}) }

@ComponentPreviews
@Composable
private fun QuantityPickerSingleSeatPreview() = PreviewTheme { QuantityPicker(quantity = 1, max = 1, onQuantityChange = {}, onConfirm = {}) }

@ComponentPreviews
@Composable
private fun HoldTimerPreview() = ComponentPreview {
    HoldTimer(secondsLeft = 412)
    HoldTimer(secondsLeft = 42) // last minute turns red
    HoldTimer(secondsLeft = 0)
}

@ComponentPreviews
@Composable
private fun TicketSummaryCardPreview() = ComponentPreview {
    val booking = PreviewData.booking()
    TicketSummaryCard(CheckoutState(PreviewData.movie.title, PreviewData.theatre.name, Async.Success(booking), PreviewData.show), booking)
}

@ComponentPreviews
@Composable
private fun TestPaymentSheetContentPreview() = PreviewTheme { TestPaymentSheetContent("₹1,770.80", {}, {}) }

@ComponentPreviews
@Composable
private fun TicketCardPreview() = ComponentPreview {
    val booking = PreviewData.booking(BookingStatus.CONFIRMED)
    TicketCard(PaymentResultState(PreviewData.movie.title, PreviewData.theatre.name, Async.Success(booking), PreviewData.show), booking)
}
