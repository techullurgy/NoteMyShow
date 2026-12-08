package com.techullurgy.notemyshow.feature.booking.presentation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.booking.domain.PaymentOutcome
import com.techullurgy.notemyshow.feature.booking.presentation.payment.TestPaymentController
import com.techullurgy.notemyshow.feature.booking.presentation.payment.TestPaymentSheetHost
import com.techullurgy.notemyshow.feature.booking.presentation.seats.QuantityPickerSheet
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.themed
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class PaymentUiTest {
    private val payment = Fixtures.booking().payment!!

    /** Shows the host and starts a payment the way CheckoutScreen does; returns the outcome reader. */
    private fun ComposeUiTest.sheet(controller: TestPaymentController): () -> PaymentOutcome? {
        var outcome by mutableStateOf<PaymentOutcome?>(null)
        themed {
            LaunchedEffect(Unit) { outcome = controller.pay(payment, "₹470.80") }
            TestPaymentSheetHost(controller)
        }
        return { outcome }
    }

    @Test
    fun approvingTheTestSheetCompletesThePayment() = runComposeUiTest {
        val settled = mutableListOf<Pair<String, Boolean>>()
        val outcome = sheet(TestPaymentController { id, ok -> settled += id to ok; AppResult.Success(Unit) })

        onNodeWithText("TEST MODE").assertIsDisplayed()
        onNodeWithText("Visa •••• 4242").assertIsDisplayed()
        onNode(hasText("Pay ₹470.80") and hasClickAction()).performClick()
        waitForIdle()

        assertEquals(PaymentOutcome.Completed, outcome())
        assertEquals(listOf(payment.paymentIntentId to true), settled)
        onNodeWithText("TEST MODE").assertDoesNotExist()
    }

    @Test
    fun decliningTheTestSheetFailsThePayment() = runComposeUiTest {
        val outcome = sheet(TestPaymentController { _, _ -> AppResult.Success(Unit) })

        onNodeWithText("Simulate a declined card").performClick()
        waitForIdle()

        assertEquals(PaymentOutcome.Failed("Card declined"), outcome())
    }

    @Test
    fun unreachableSimulatorFailsWithAFriendlyMessage() = runComposeUiTest {
        val outcome = sheet(TestPaymentController { _, _ -> AppResult.Failure(AppError.Network) })

        onNode(hasText("Pay ₹470.80") and hasClickAction()).performClick()
        waitForIdle()

        assertEquals(PaymentOutcome.Failed("Could not reach the payment service"), outcome())
    }

    @Test
    fun noRequestMeansNoSheet() = runComposeUiTest {
        themed { TestPaymentSheetHost(TestPaymentController { _, _ -> AppResult.Success(Unit) }) }

        onNodeWithText("TEST MODE").assertDoesNotExist()
    }

    @Test
    fun cancellingAPendingRequestReturnsCancelledAndClearsIt() = runTest {
        val controller = TestPaymentController { _, _ -> AppResult.Success(Unit) }
        val result = async { controller.pay(payment, "₹1") }
        yield()
        controller.cancel(controller.request!!)

        assertEquals(PaymentOutcome.Cancelled, result.await())
        assertNull(controller.request)
    }

    @Test
    fun quantitySheetConfirmsTheChosenCount() = runComposeUiTest {
        val confirmed = mutableListOf<Int>()
        themed { QuantityPickerSheet(initial = 2, max = 5, onConfirm = { confirmed += it }, onDismiss = {}) }

        onNodeWithText("How many seats?").assertIsDisplayed()
        (1..5).forEach { onNodeWithText("$it").assertExists() }
        onNodeWithText("6").assertDoesNotExist()
        onNodeWithText("Select 2 seats").assertIsDisplayed()
        onNodeWithText("1").performClick()
        onNodeWithText("Select 1 seat").performClick()
        onNodeWithText("4").performClick()
        onNodeWithText("Select 4 seats").performClick()

        assertEquals(listOf(1, 4), confirmed)
    }

    @Test
    fun quantitySheetWithASingleAllowedSeat() = runComposeUiTest {
        val confirmed = mutableListOf<Int>()
        themed { QuantityPickerSheet(initial = 1, max = 1, onConfirm = { confirmed += it }, onDismiss = {}) }

        onNodeWithText("2").assertDoesNotExist()
        onNodeWithText("Select 1 seat").performClick()
        assertEquals(listOf(1), confirmed)
    }
}
