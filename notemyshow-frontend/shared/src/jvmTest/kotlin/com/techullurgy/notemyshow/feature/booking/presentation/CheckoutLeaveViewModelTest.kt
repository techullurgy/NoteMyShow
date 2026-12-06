package com.techullurgy.notemyshow.feature.booking.presentation

import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.booking.domain.AwaitBookingConfirmationUseCase
import com.techullurgy.notemyshow.feature.booking.domain.BookingRepository
import com.techullurgy.notemyshow.feature.booking.domain.BookingSession
import com.techullurgy.notemyshow.feature.booking.domain.CancelBookingUseCase
import com.techullurgy.notemyshow.feature.booking.domain.GetBookingUseCase
import com.techullurgy.notemyshow.feature.booking.domain.PaymentOutcome
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutAction
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutEvent
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutViewModel
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import com.techullurgy.notemyshow.testutil.VirtualClock
import com.techullurgy.notemyshow.testutil.record
import dev.mokkery.answering.returns
import dev.mokkery.answering.sequentially
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** Leaving checkout, and how it interacts with an in-flight payment and the hold timer. */
class CheckoutLeaveViewModelTest : CheckoutViewModelTestBase() {
    @Test
    fun leavingReleasesTheSeatsAndExits() = runTest(dispatcher) {
        pendingInSession()
        val vm = vm()
        val events = record(vm.events)
        runCurrent()
        vm.onAction(CheckoutAction.Leave)
        runCurrent()

        verifySuspend(exactly(1)) { bookings.cancel("NMS1") }
        assertEquals(listOf<CheckoutEvent>(CheckoutEvent.Exit), events)
        advanceTimeBy(10 * 60_000)
        // Mokkery consumes verified calls: the stopped timer must not cancel a second time.
        verifySuspend(exactly(0)) { bookings.cancel(any()) }
    }

    @Test
    fun leavingIsBlockedWhilePaymentIsInProgress() = runTest(dispatcher) {
        pendingInSession()
        val vm = vm()
        val events = record(vm.events)
        runCurrent()
        vm.onAction(CheckoutAction.Pay)
        vm.onAction(CheckoutAction.Leave)
        runCurrent()

        verifySuspend(exactly(0)) { bookings.cancel(any()) }
        assertTrue(events.none { it == CheckoutEvent.Exit })
    }

    @Test
    fun holdRunningOutMidPaymentDoesNotCancel() = runTest(dispatcher) {
        pendingInSession()
        val vm = vm()
        runCurrent()
        vm.onAction(CheckoutAction.Pay)
        advanceTimeBy(9 * 60_000)
        verifySuspend(exactly(0)) { bookings.cancel(any()) }
        assertEquals(0, vm.state.value.secondsLeft)
    }
}
