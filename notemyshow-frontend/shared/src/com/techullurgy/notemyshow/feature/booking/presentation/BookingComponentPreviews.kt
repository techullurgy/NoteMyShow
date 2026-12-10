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
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.core.designsystem.preview.CaseProvider
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentCase
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewCase
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.Sample
import com.techullurgy.notemyshow.core.designsystem.preview.sample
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
private val seat = SeatLayoutRules.seats(hall.layout).first()

// --- Seats ---

internal class SeatCellCases : CaseProvider<Sample>(
    "Available" sample { SeatCell(seat.copy(state = SeatState.Available), selected = false, onClick = {}, modifier = Modifier.size(32.dp)) },
    "Selected" sample { SeatCell(seat.copy(state = SeatState.Available), selected = true, onClick = {}, modifier = Modifier.size(32.dp)) },
    "Sold" sample { SeatCell(seat.copy(state = SeatState.Booked), selected = false, onClick = {}, modifier = Modifier.size(32.dp)) },
    "Not available" sample { SeatCell(seat.copy(state = SeatState.NotAvailable), selected = false, onClick = {}, modifier = Modifier.size(32.dp)) },
)

@ComponentPreviews
@Composable
private fun SeatCellPreview(@PreviewParameter(SeatCellCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class SeatDecorationCases : CaseProvider<Sample>(
    "Section headers" sample { hall.sections.forEach { SectionHeader(it, PreviewData.show.currency) } },
    "Row labels" sample { Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) { listOf("A", "B", "C").forEach { RowLabel(it) } } },
    "Screen indicator" sample { ScreenIndicator() },
    "Legend" sample { SeatLegend(Modifier.fillMaxWidth()) },
)

@ComponentPreviews
@Composable
private fun SeatDecorationsPreview(@PreviewParameter(SeatDecorationCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

/** The seat map and its mini map, with nothing, a pair and a full booking selected. */
internal class SeatMapCases : CaseProvider<Sample>(
    "Nothing selected" sample { SeatMapSample(emptySet()) },
    "Two selected" sample { SeatMapSample(previewFreeSeats.take(2).toSet()) },
    "Ten selected" sample { SeatMapSample(previewFreeSeats.take(10).toSet()) },
    "Mini map, two selected" sample { MiniMapSample(previewFreeSeats.take(2).toSet()) },
)

@Composable
private fun SeatMapSample(selected: Set<String>) {
    SeatMap(
        rows = hall.rows,
        cols = hall.cols,
        cells = hall.layout,
        sections = hall.sections,
        selected = selected,
        onSeatClick = {},
        state = rememberSeatMapState("preview"),
        modifier = Modifier.fillMaxWidth().height(420.dp),
        sectionHeader = { SectionHeader(it, PreviewData.show.currency) },
        rowLabel = { RowLabel(it) },
    )
}

@Composable
private fun MiniMapSample(selected: Set<String>) {
    val density = LocalDensity.current
    val metrics = remember(density) { SeatMapMetrics(hall.rows, hall.cols, hall.sections, density) }
    SeatMiniMap(metrics, SeatLayoutRules.seats(hall.layout), selected, rememberSeatMapState("mini-preview"))
}

@ComponentPreviews
@Composable
private fun SeatMapPreview(@PreviewParameter(SeatMapCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class QuantityPickerCases : CaseProvider<Sample>(
    "Three of ten" sample { QuantityPicker(quantity = 3, max = 10, onQuantityChange = {}, onConfirm = {}) },
    "At the limit" sample { QuantityPicker(quantity = 10, max = 10, onQuantityChange = {}, onConfirm = {}) },
    "Single seat" sample { QuantityPicker(quantity = 1, max = 1, onQuantityChange = {}, onConfirm = {}) },
)

@ComponentPreviews
@Composable
private fun QuantityPickerPreview(@PreviewParameter(QuantityPickerCases::class) case: PreviewCase<Sample>) = ComponentCase(case, padded = false)

// --- Checkout and ticket ---

private val pending = PreviewData.booking()
private val checkout = CheckoutState(PreviewData.movie.title, PreviewData.theatre.name, Async.Success(pending), PreviewData.show)

internal class HoldTimerCases : CaseProvider<Sample>(
    "Plenty of time" sample { HoldTimer(secondsLeft = 412) },
    "Last minute" sample { HoldTimer(secondsLeft = 42) },
    "Expired" sample { HoldTimer(secondsLeft = 0) },
)

@ComponentPreviews
@Composable
private fun HoldTimerPreview(@PreviewParameter(HoldTimerCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class TicketCases : CaseProvider<Sample>(
    "Checkout summary" sample { TicketSummaryCard(checkout, pending) },
    "Checkout summary, one seat" sample {
        val one = PreviewData.booking(seats = listOf("C5"))
        TicketSummaryCard(checkout.copy(booking = Async.Success(one)), one)
    },
    "Ticket, confirmed" sample { PreviewData.booking(BookingStatus.CONFIRMED).let { TicketCard(result(it), it) } },
    "Ticket, many seats" sample {
        PreviewData.booking(BookingStatus.CONFIRMED, previewFreeSeats.take(6)).let { TicketCard(result(it), it) }
    },
)

private fun result(booking: com.techullurgy.notemyshow.common.dto.BookingDto) =
    PaymentResultState(PreviewData.movie.title, PreviewData.theatre.name, Async.Success(booking), PreviewData.show)

@ComponentPreviews
@Composable
private fun TicketPreview(@PreviewParameter(TicketCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class TestPaymentSheetCases : CaseProvider<Sample>(
    "Test payment sheet" sample { TestPaymentSheetContent("₹1,770.80", {}, {}) },
    "Large amount" sample { TestPaymentSheetContent("₹17,708.00", {}, {}) },
)

@ComponentPreviews
@Composable
private fun TestPaymentSheetPreview(@PreviewParameter(TestPaymentSheetCases::class) case: PreviewCase<Sample>) = ComponentCase(case, padded = false)
