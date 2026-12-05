package com.techullurgy.notemyshow.feature.booking

import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.booking.domain.BookingRepository
import com.techullurgy.notemyshow.feature.booking.domain.BookingSession
import com.techullurgy.notemyshow.feature.booking.domain.CreateBookingUseCase
import com.techullurgy.notemyshow.feature.booking.domain.SeatSelectionPolicy
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionAction
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionEvent
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionViewModel
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SeatSelectionViewModelTest : MainDispatcherTest() {
    private val shows = mock<ShowRepository> { everySuspend { seatLayout(any()) } returns AppResult.Success(Fixtures.layout) }
    private val bookings = mock<BookingRepository>()

    private fun viewModel() = SeatSelectionViewModel(
        session = BookingSession(Fixtures.show.id, "Movie", "Cinema", shows),
        policy = SeatSelectionPolicy(),
        createBooking = CreateBookingUseCase(bookings),
    )

    private fun seat(name: String) = Fixtures.row.filterIsInstance<SeatLayoutCell.Seat>().first { it.name == name }

    @Test
    fun loadsLayoutAndAsksForQuantityFirst() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        assertIs<Async.Success<*>>(vm.state.value.layout)
        assertTrue(vm.state.value.askQuantity)
    }

    @Test
    fun proceedIsEnabledOnlyWhenSelectionMatchesQuantity() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(2))
        vm.onAction(SeatSelectionAction.SeatTapped(seat("A6")))
        assertFalse(vm.state.value.canProceed)

        vm.onAction(SeatSelectionAction.SeatTapped(seat("A4")))
        assertEquals(listOf("A6", "A4"), vm.state.value.selected)
        assertTrue(vm.state.value.canProceed)
        assertEquals(40_000L, vm.state.value.price?.ticketsMinor)
    }

    @Test
    fun successfulBookingOpensCheckout() = runTest(dispatcher) {
        everySuspend { bookings.create(any(), any()) } returns AppResult.Success(Fixtures.booking())
        val vm = viewModel()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(2))
        vm.onAction(SeatSelectionAction.SeatTapped(seat("A4")))
        vm.onAction(SeatSelectionAction.Proceed)

        assertEquals(SeatSelectionEvent.OpenCheckout("NMS1"), vm.events.first())
    }

    @Test
    fun takenSeatsAreDroppedAndUserIsTold() = runTest(dispatcher) {
        everySuspend { bookings.create(any(), any()) } returns AppResult.Failure(AppError.SeatsUnavailable(listOf("A5")))
        val vm = viewModel()
        advanceUntilIdle()
        vm.onAction(SeatSelectionAction.QuantityChosen(2))
        vm.onAction(SeatSelectionAction.SeatTapped(seat("A4")))
        vm.onAction(SeatSelectionAction.Proceed)
        advanceUntilIdle()

        assertEquals(listOf("A4"), vm.state.value.selected)
        assertTrue(vm.state.value.message.orEmpty().contains("A5"))
    }
}
