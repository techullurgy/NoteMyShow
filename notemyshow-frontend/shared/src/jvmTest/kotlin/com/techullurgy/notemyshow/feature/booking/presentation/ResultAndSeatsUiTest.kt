package com.techullurgy.notemyshow.feature.booking.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.booking.domain.BookingRepository
import com.techullurgy.notemyshow.feature.booking.domain.BookingSession
import com.techullurgy.notemyshow.feature.booking.domain.GetBookingUseCase
import com.techullurgy.notemyshow.feature.booking.presentation.result.PaymentResultScreen
import com.techullurgy.notemyshow.feature.booking.presentation.result.PaymentResultViewModel
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionAction
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionContent
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionState
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.themed
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ResultAndSeatsUiTest {
    private val bookings = mock<BookingRepository>()
    private val shows = mock<ShowRepository> { everySuspend { seatLayout(any()) } returns AppResult.Success(Fixtures.layout) }
    private fun resultVm() = PaymentResultViewModel("NMS1", BookingSession(Fixtures.show.id, "Leo", "PVR Grand", shows), GetBookingUseCase(bookings))

    private fun androidx.compose.ui.test.ComposeUiTest.awaitText(text: String) =
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun confirmedBookingShowsTheTicket() = runComposeUiTest {
        everySuspend { bookings.get("NMS1") } returns AppResult.Success(Fixtures.booking(BookingStatus.CONFIRMED))
        var done = 0
        themed { PaymentResultScreen("NMS1", { done++ }, {}, resultVm()) }

        awaitText("Booking confirmed!")
        onNodeWithText("BOOKING ID").assertExists()
        onNodeWithText("NMS1").assertExists()
        onNode(hasText(" paid", substring = true)).assertExists()
        onNodeWithText("Choose seats again").assertDoesNotExist()
        onNodeWithText("Done").performClick()
        assertEquals(1, done)
    }

    @Test
    fun failedBookingShowsItsReasonAndBothWaysOut() = runComposeUiTest {
        val failed = Fixtures.booking(BookingStatus.FAILED).copy(failureReason = "Your bank declined the payment")
        everySuspend { bookings.get("NMS1") } returns AppResult.Success(failed)
        var retry = 0
        var home = 0
        themed { PaymentResultScreen("NMS1", { home++ }, { retry++ }, resultVm()) }

        awaitText("Payment failed")
        onNodeWithText("Your bank declined the payment").assertExists()
        onNodeWithText("BOOKING ID").assertDoesNotExist()
        onNodeWithText("Choose seats again").performClick()
        onNodeWithText("Back to home").performClick()
        assertEquals(1, retry)
        assertEquals(1, home)
    }

    @Test
    fun failureWithoutReasonExplainsNoMoneyWasTaken() = runComposeUiTest {
        everySuspend { bookings.get("NMS1") } returns AppResult.Success(Fixtures.booking(BookingStatus.CANCELLED).copy(failureReason = null))
        themed { PaymentResultScreen("NMS1", {}, {}, resultVm()) }

        awaitText("Your seats were released. No money was taken.")
    }

    @Test
    fun loadErrorOffersRetry() = runComposeUiTest {
        everySuspend { bookings.get("NMS1") } returns AppResult.Failure(AppError.Network)
        themed { PaymentResultScreen("NMS1", {}, {}, resultVm()) }

        awaitText(AppError.Network.userMessage())
        everySuspend { bookings.get("NMS1") } returns AppResult.Success(Fixtures.booking(BookingStatus.CONFIRMED))
        onNodeWithText("Try again").performClick()
        awaitText("Booking confirmed!")
    }

    // --- Seat selection (stateless content) ---

    private val loaded = SeatSelectionState("Leo", "PVR Grand", Async.Success(Fixtures.layout), quantity = 2, askQuantity = false)

    @Test
    fun seatsAreLabelledByStateAndTapsAreForwarded() = runComposeUiTest {
        val actions = mutableListOf<SeatSelectionAction>()
        themed { SeatSelectionContent(loaded.copy(selected = listOf("A4")), { actions += it }, {}) }

        onNodeWithContentDescription("Seat A4, selected").assertIsSelected()
        onNodeWithContentDescription("Seat A2, sold").assertExists()
        onNodeWithContentDescription("Seat A1, available").performClick()
        onNodeWithContentDescription("Seat A2, sold").performClick() // sold seats are not clickable

        assertEquals(listOf<SeatSelectionAction>(SeatSelectionAction.SeatTapped(Fixtures.seat(0, 0, "A1"))), actions)
    }

    @Test
    fun partialSelectionAsksForMoreSeats() = runComposeUiTest {
        themed { SeatSelectionContent(loaded.copy(selected = listOf("A4")), {}, {}) }

        onNodeWithText("Pick 1 more").assertIsNotEnabled()
        onNodeWithText("2 tickets").assertIsDisplayed()
    }

    @Test
    fun fullSelectionCanProceed() = runComposeUiTest {
        val actions = mutableListOf<SeatSelectionAction>()
        themed { SeatSelectionContent(loaded.copy(selected = listOf("A4", "A5")), { actions += it }, {}) }

        onNode(hasText("2/2", substring = true)).assertExists()
        onNodeWithText("Proceed").performClick()
        onNodeWithContentDescription("Change ticket count").performClick()

        assertEquals(listOf(SeatSelectionAction.Proceed, SeatSelectionAction.EditQuantity), actions)
    }

    @Test
    fun noSelectionHidesTheActionBarAndSingularTicketLabel() = runComposeUiTest {
        themed { SeatSelectionContent(loaded.copy(quantity = 1), {}, {}) }

        onNodeWithText("1 ticket").assertIsDisplayed()
        onNodeWithText("Proceed").assertDoesNotExist()
        onNodeWithText("Pick 1 more").assertDoesNotExist()
    }

    @Test
    fun quantitySheetOpensOnlyOnceTheLayoutIsLoaded() = runComposeUiTest {
        var state by mutableStateOf(SeatSelectionState("Leo", "PVR", askQuantity = true))
        themed { SeatSelectionContent(state, {}, {}) }

        onNodeWithText("How many seats?").assertDoesNotExist()
        state = loaded.copy(askQuantity = true)
        awaitText("How many seats?")
    }

    @Test
    fun layoutErrorOffersRetryAndMessagesAreShown() = runComposeUiTest {
        val actions = mutableListOf<SeatSelectionAction>()
        themed {
            SeatSelectionContent(
                loaded.copy(layout = Async.Failure(AppError.Network), message = "Those seats were just taken"),
                { actions += it },
                {},
            )
        }

        onNodeWithText("Those seats were just taken").assertIsDisplayed()
        onNodeWithText("Try again").performClick()
        assertEquals(listOf<SeatSelectionAction>(SeatSelectionAction.Retry), actions)
    }
}
