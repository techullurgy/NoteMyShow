package com.techullurgy.notemyshow.feature.booking.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.core.format.Formatters
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutAction
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutContent
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutState
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.formatCountdown
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.themed
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CheckoutUiTest {
    private val booking = Fixtures.booking()
    private val ready = CheckoutState("Leo", "PVR Grand", Async.Success(booking), Fixtures.show, secondsLeft = 125)
    private fun money(minor: Long) = Formatters.money(minor, booking.price.currency)

    @Test
    fun countdownIsMinutesAndPaddedSeconds() {
        assertEquals("0:00", formatCountdown(0))
        assertEquals("0:09", formatCountdown(9))
        assertEquals("1:00", formatCountdown(60))
        assertEquals("8:00", formatCountdown(480))
        assertEquals("12:05", formatCountdown(725))
    }

    @Test
    fun readyCheckoutShowsTicketAndPriceBreakdown() = runComposeUiTest {
        themed { CheckoutContent(ready, {}, {}) }

        onNodeWithText("Review & pay").assertIsDisplayed()
        onNodeWithText("Seats held for 2:05").assertIsDisplayed()
        onNodeWithText("Leo").assertIsDisplayed()
        onNodeWithText("PVR Grand").assertIsDisplayed()
        onNodeWithText("Seats: ${SeatLayoutRules.displayLabel(booking.seats)}").assertIsDisplayed()
        onNodeWithText("Tickets (2)").assertIsDisplayed()
        onNodeWithText(money(booking.price.ticketsMinor)).assertIsDisplayed()
        onNodeWithText("Convenience fee").assertIsDisplayed()
        onNodeWithText("GST on fee").assertIsDisplayed()
        onNodeWithText("Amount payable").assertIsDisplayed()
        // Once in the price card, once in the sticky action bar.
        onAllNodesWithText(money(booking.price.totalMinor)).assertCountEquals(2)
        assertEquals("₹470.80", money(booking.price.totalMinor))
    }

    @Test
    fun payAndBackAreForwarded() = runComposeUiTest {
        val actions = mutableListOf<CheckoutAction>()
        var backs = 0
        themed { CheckoutContent(ready, { actions += it }, { backs++ }) }

        onNodeWithText("Pay now").performClick()
        onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf<CheckoutAction>(CheckoutAction.Pay), actions)
        assertEquals(1, backs)
    }

    @Test
    fun expiredHoldDisablesPay() = runComposeUiTest {
        themed { CheckoutContent(ready.copy(secondsLeft = 0), {}, {}) }

        onNodeWithText("Seats held for 0:00").assertIsDisplayed()
        onNodeWithText("Pay now").assertIsNotEnabled()
    }

    @Test
    fun busyStatesHideTheButtonLabel() = runComposeUiTest {
        var state by mutableStateOf(ready.copy(paying = true))
        themed { CheckoutContent(state, {}, {}) }

        onNodeWithText("Pay now").assertDoesNotExist()
        state = ready.copy(confirming = true)
        waitForIdle()
        onNodeWithText("Pay now").assertDoesNotExist()
        onNodeWithText("Confirming…").assertDoesNotExist()
        state = ready
        waitForIdle()
        onNodeWithText("Pay now").assertIsDisplayed()
    }

    @Test
    fun messageIsShownUnderThePrice() = runComposeUiTest {
        themed { CheckoutContent(ready.copy(message = "Card declined"), {}, {}) }

        onNodeWithText("Card declined").assertIsDisplayed()
    }

    @Test
    fun loadingHasNoPayBar() = runComposeUiTest {
        themed { CheckoutContent(CheckoutState("Leo", "PVR"), {}, {}) }

        onNodeWithText("Review & pay").assertIsDisplayed()
        onNodeWithText("Pay now").assertDoesNotExist()
        onNodeWithText("Amount payable").assertDoesNotExist()
    }

    @Test
    fun failureOffersRetry() = runComposeUiTest {
        val actions = mutableListOf<CheckoutAction>()
        themed { CheckoutContent(CheckoutState("Leo", "PVR", Async.Failure(AppError.Network)), { actions += it }, {}) }

        onNodeWithText(AppError.Network.userMessage()).assertIsDisplayed()
        onNodeWithText("Pay now").assertDoesNotExist()
        onNodeWithText("Try again").performClick()
        assertEquals(listOf<CheckoutAction>(CheckoutAction.Retry), actions)
    }
}
