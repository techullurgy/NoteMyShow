package com.techullurgy.notemyshow.feature.booking.presentation

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.booking.domain.BookingRepository
import com.techullurgy.notemyshow.feature.booking.domain.BookingSession
import com.techullurgy.notemyshow.feature.booking.domain.CreateBookingUseCase
import com.techullurgy.notemyshow.feature.booking.domain.SeatSelectionPolicy
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionAction
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionState
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionViewModel
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.sequentially
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SeatSelectionViewModelEdgeTest : MainDispatcherTest() {
    private val shows = mock<ShowRepository> { everySuspend { seatLayout(any()) } returns AppResult.Success(Fixtures.layout) }
    private val bookings = mock<BookingRepository>()
    private fun vm() = SeatSelectionViewModel(BookingSession(Fixtures.show.id, "M", "T", shows), SeatSelectionPolicy(), CreateBookingUseCase(bookings))
    private fun seat(name: String) = Fixtures.row.filterIsInstance<SeatLayoutCell.Seat>().first { it.name == name }

    @Test
    fun defaultsBeforeAnythingLoads() {
        val state = SeatSelectionState("M", "T")
        assertEquals(SeatSelectionState.DEFAULT_QUANTITY, state.quantity)
        assertEquals(10, state.maxQuantity)
        assertNull(state.price)
        assertFalse(state.canProceed)
    }

    @Test
    fun quantityIsClampedToTheShowLimit() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(0))
        assertEquals(1, vm.state.value.quantity)
        vm.onAction(SeatSelectionAction.QuantityChosen(99))
        assertEquals(10, vm.state.value.quantity)
        assertFalse(vm.state.value.askQuantity)
    }

    @Test
    fun aShowAllowingNoSeatsStillAllowsOneInsteadOfCrashing() = runTest(dispatcher) {
        everySuspend { shows.seatLayout(any()) } returns AppResult.Success(Fixtures.layout.copy(maxSelectableSeats = 0))
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(3))
        assertEquals(1, vm.state.value.quantity)
    }

    @Test
    fun quantitySheetCanBeReopenedAndDismissed() = runTest(dispatcher) {
        val vm = vm()
        vm.onAction(SeatSelectionAction.DismissQuantity)
        assertFalse(vm.state.value.askQuantity)
        vm.onAction(SeatSelectionAction.EditQuantity)
        assertTrue(vm.state.value.askQuantity)
    }

    @Test
    fun loweringTheQuantityKeepsTheEarliestPicks() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(3))
        vm.onAction(SeatSelectionAction.SeatTapped(seat("A4")))
        assertEquals(listOf("A4", "A5", "A6"), vm.state.value.selected)

        vm.onAction(SeatSelectionAction.QuantityChosen(1))
        assertEquals(listOf("A4"), vm.state.value.selected)
        assertTrue(vm.state.value.canProceed)
    }

    @Test
    fun tapsBeforeTheLayoutLoadsAreIgnored() = runTest(dispatcher) {
        val vm = vm()
        vm.onAction(SeatSelectionAction.SeatTapped(seat("A1")))
        assertTrue(vm.state.value.selected.isEmpty())
    }

    @Test
    fun layoutFailureCanBeRetried() = runTest(dispatcher) {
        everySuspend { shows.seatLayout(any()) } sequentially {
            returns(AppResult.Failure(AppError.Network))
            returns(AppResult.Success(Fixtures.layout))
        }
        val vm = vm()
        advanceUntilIdle()
        assertEquals(Async.Failure(AppError.Network), vm.state.value.layout)

        vm.onAction(SeatSelectionAction.Retry)
        assertEquals(Async.Loading, vm.state.value.layout)
        advanceUntilIdle()
        assertIs<Async.Success<*>>(vm.state.value.layout)
    }

    @Test
    fun proceedingWithAnIncompleteSelectionDoesNothing() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(3))
        vm.onAction(SeatSelectionAction.SeatTapped(seat("A1")))
        vm.onAction(SeatSelectionAction.Proceed)
        advanceUntilIdle()
        verifySuspend(exactly(0)) { bookings.create(any(), any()) }
    }

    @Test
    fun otherBookingErrorsKeepTheSelectionAndCanBeDismissed() = runTest(dispatcher) {
        everySuspend { bookings.create(any(), any()) } returns AppResult.Failure(AppError.Network)
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(1))
        vm.onAction(SeatSelectionAction.SeatTapped(seat("A1")))
        vm.onAction(SeatSelectionAction.Proceed)
        advanceUntilIdle()

        assertEquals(listOf("A1"), vm.state.value.selected)
        assertEquals("You seem to be offline. Check your connection and try again.", vm.state.value.message)
        assertFalse(vm.state.value.submitting)

        vm.onAction(SeatSelectionAction.MessageShown)
        assertNull(vm.state.value.message)
    }

    @Test
    fun takenSeatsRefreshTheMapWithoutBlankingIt() = runTest(dispatcher) {
        everySuspend { bookings.create(any(), any()) } returns AppResult.Failure(AppError.SeatsUnavailable(listOf("A1")))
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(1))
        vm.onAction(SeatSelectionAction.SeatTapped(seat("A1")))
        vm.onAction(SeatSelectionAction.Proceed)
        runCurrent()

        assertIs<Async.Success<*>>(vm.state.value.layout)
        advanceUntilIdle()
        verifySuspend(exactly(2)) { shows.seatLayout(any()) }
    }

    @Test
    fun doubleProceedCreatesOneBooking() = runTest(dispatcher) {
        everySuspend { bookings.create(any(), any()) } calls { delay(500); AppResult.Success(Fixtures.booking()) }
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(1))
        vm.onAction(SeatSelectionAction.SeatTapped(seat("A1")))
        vm.onAction(SeatSelectionAction.Proceed)
        runCurrent()
        assertFalse(vm.state.value.canProceed)
        vm.onAction(SeatSelectionAction.Proceed)
        advanceUntilIdle()
        verifySuspend(exactly(1)) { bookings.create(any(), any()) }
    }

    @Test
    fun priceIncludesFeesForTheSelection() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(1))
        vm.onAction(SeatSelectionAction.SeatTapped(seat("A1")))
        val price = vm.state.value.price!!
        assertEquals(20_000, price.ticketsMinor)
        assertEquals(3_000, price.convenienceFeeMinor)
        assertEquals(540, price.taxesMinor)
        assertEquals(23_540, price.totalMinor)
    }
}
