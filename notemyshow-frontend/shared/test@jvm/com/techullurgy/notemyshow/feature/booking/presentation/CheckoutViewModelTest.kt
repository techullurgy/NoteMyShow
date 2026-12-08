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

class CheckoutViewModelTest : CheckoutViewModelTestBase() {
    @Test
    fun usesTheBookingFromTheFlowWithoutRefetching() = runTest(dispatcher) {
        pendingInSession()
        val vm = vm()
        runCurrent()

        assertEquals(Async.Success(Fixtures.booking()), vm.state.value.booking)
        assertEquals(Fixtures.show, vm.state.value.show)
        assertEquals(480, vm.state.value.secondsLeft)
        assertEquals("Kite Festival", vm.state.value.movieTitle)
        verifySuspend(exactly(0)) { bookings.get(any()) }
    }

    @Test
    fun fetchesWhenTheFlowWasLostAndRetriesAfterFailure() = runTest(dispatcher) {
        everySuspend { bookings.get("NMS1") } sequentially {
            returns(AppResult.Failure(AppError.Network))
            returns(AppResult.Success(Fixtures.booking()))
        }
        val vm = vm()
        runCurrent()
        assertEquals(Async.Failure(AppError.Network), vm.state.value.booking)

        vm.onAction(CheckoutAction.Retry)
        runCurrent()
        assertIs<Async.Success<*>>(vm.state.value.booking)
    }

    @Test
    fun timerTicksEverySecond() = runTest(dispatcher) {
        pendingInSession()
        val vm = vm()
        runCurrent()
        advanceTimeBy(60_000)
        runCurrent()
        assertEquals(420, vm.state.value.secondsLeft)
    }

    @Test
    fun expiredHoldReleasesSeatsAndShowsTheResult() = runTest(dispatcher) {
        pendingInSession()
        val vm = vm()
        val events = record(vm.events)
        advanceTimeBy(8 * 60_000 + 1)

        assertEquals(0, vm.state.value.secondsLeft)
        verifySuspend(exactly(1)) { bookings.cancel("NMS1") }
        assertEquals(listOf<CheckoutEvent>(CheckoutEvent.ShowResult("NMS1")), events)
    }

    @Test
    fun settledBookingGoesStraightToTheResultAndIsNeverCancelled() = runTest(dispatcher) {
        everySuspend { bookings.get("NMS1") } returns AppResult.Success(Fixtures.booking(BookingStatus.CONFIRMED))
        val vm = vm()
        val events = record(vm.events)
        advanceTimeBy(10 * 60_000)

        assertEquals(listOf<CheckoutEvent>(CheckoutEvent.ShowResult("NMS1")), events)
        verifySuspend(exactly(0)) { bookings.cancel(any()) }
    }

    @Test
    fun payLaunchesThePaymentSheetOnce() = runTest(dispatcher) {
        pendingInSession()
        val vm = vm()
        val events = record(vm.events)
        runCurrent()

        vm.onAction(CheckoutAction.Pay)
        vm.onAction(CheckoutAction.Pay)
        runCurrent()

        val booking = Fixtures.booking()
        assertEquals(listOf<CheckoutEvent>(CheckoutEvent.LaunchPayment(booking.payment!!, "₹470.80")), events)
        assertTrue(vm.state.value.paying && vm.state.value.busy)
    }

    @Test
    fun payWithoutPaymentDetailsExplainsInsteadOfLaunching() = runTest(dispatcher) {
        session.onBooking(Fixtures.booking().copy(payment = null))
        val vm = vm()
        val events = record(vm.events)
        runCurrent()

        vm.onAction(CheckoutAction.Pay)
        runCurrent()
        assertEquals("Payment could not be started. Please try again.", vm.state.value.message)
        assertTrue(events.isEmpty())
    }

    @Test
    fun payBeforeTheBookingLoadsDoesNothing() = runTest(dispatcher) {
        everySuspend { bookings.get(any()) } returns AppResult.Failure(AppError.Network)
        val vm = vm()
        val events = record(vm.events)
        runCurrent()
        vm.onAction(CheckoutAction.Pay)
        runCurrent()
        assertTrue(events.isEmpty())
        assertFalse(vm.state.value.paying)
    }

    @Test
    fun cancelledSheetKeepsTheHold() = runTest(dispatcher) {
        pendingInSession()
        val vm = vm()
        runCurrent()
        vm.onAction(CheckoutAction.Pay)
        vm.onAction(CheckoutAction.PaymentFinished(PaymentOutcome.Cancelled))

        assertFalse(vm.state.value.busy)
        assertEquals("Payment cancelled. Your seats are held until the timer ends.", vm.state.value.message)
        verifySuspend(exactly(0)) { bookings.cancel(any()) }
    }

    @Test
    fun completedPaymentWaitsForTheServerThenShowsTheResult() = runTest(dispatcher) {
        pendingInSession()
        everySuspend { bookings.get("NMS1") } returns AppResult.Success(Fixtures.booking(BookingStatus.CONFIRMED))
        val vm = vm()
        val events = record(vm.events)
        runCurrent()
        vm.onAction(CheckoutAction.Pay)
        vm.onAction(CheckoutAction.PaymentFinished(PaymentOutcome.Completed))
        assertTrue(vm.state.value.confirming)
        runCurrent()

        assertFalse(vm.state.value.confirming)
        assertEquals(BookingStatus.CONFIRMED, session.booking.value?.status)
        assertEquals(CheckoutEvent.ShowResult("NMS1"), events.last())

        advanceTimeBy(10 * 60_000)
        verifySuspend(exactly(0)) { bookings.cancel(any()) }
    }

    @Test
    fun failedSheetStillAsksTheServerForTheFinalWord() = runTest(dispatcher) {
        pendingInSession()
        everySuspend { bookings.get("NMS1") } returns AppResult.Success(Fixtures.booking(BookingStatus.FAILED))
        val vm = vm()
        val events = record(vm.events)
        runCurrent()
        vm.onAction(CheckoutAction.PaymentFinished(PaymentOutcome.Failed("declined")))
        runCurrent()
        assertEquals(CheckoutEvent.ShowResult("NMS1"), events.last())
    }

    @Test
    fun stillPendingAfterPollingLetsTheUserTryAgain() = runTest(dispatcher) {
        pendingInSession()
        everySuspend { bookings.get("NMS1") } returns AppResult.Success(Fixtures.booking())
        val vm = vm()
        val events = record(vm.events)
        runCurrent()
        vm.onAction(CheckoutAction.PaymentFinished(PaymentOutcome.Completed))
        advanceTimeBy(100)

        assertFalse(vm.state.value.confirming)
        assertEquals("Still waiting for the bank. You can try paying again.", vm.state.value.message)
        assertTrue(events.none { it is CheckoutEvent.ShowResult })
    }
}
