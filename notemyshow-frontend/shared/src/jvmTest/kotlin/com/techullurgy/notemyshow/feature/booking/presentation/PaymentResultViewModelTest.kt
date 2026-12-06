package com.techullurgy.notemyshow.feature.booking.presentation

import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.booking.domain.BookingRepository
import com.techullurgy.notemyshow.feature.booking.domain.BookingSession
import com.techullurgy.notemyshow.feature.booking.domain.GetBookingUseCase
import com.techullurgy.notemyshow.feature.booking.presentation.result.PaymentResultAction
import com.techullurgy.notemyshow.feature.booking.presentation.result.PaymentResultViewModel
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import dev.mokkery.answering.returns
import dev.mokkery.answering.sequentially
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PaymentResultViewModelTest : MainDispatcherTest() {
    private val bookings = mock<BookingRepository>()
    private val shows = mock<ShowRepository> { everySuspend { seatLayout(any()) } returns AppResult.Success(Fixtures.layout) }
    private fun vm() = PaymentResultViewModel("NMS1", BookingSession(Fixtures.show.id, "Movie", "Cinema", shows), GetBookingUseCase(bookings))

    @Test
    fun confirmedBookingIsASuccessWithShowDetails() = runTest(dispatcher) {
        everySuspend { bookings.get("NMS1") } returns AppResult.Success(Fixtures.booking(BookingStatus.CONFIRMED))
        val vm = vm()
        assertEquals(Async.Loading, vm.state.value.booking)
        advanceUntilIdle()

        assertTrue(vm.state.value.succeeded)
        assertEquals(Fixtures.show, vm.state.value.show)
        assertEquals("Movie", vm.state.value.movieTitle)
    }

    @Test
    fun everyOtherStatusIsNotASuccess() = runTest(dispatcher) {
        for (status in BookingStatus.entries - BookingStatus.CONFIRMED) {
            everySuspend { bookings.get("NMS1") } returns AppResult.Success(Fixtures.booking(status))
            val vm = vm()
            advanceUntilIdle()
            assertFalse(vm.state.value.succeeded, status.name)
        }
    }

    @Test
    fun loadFailureCanBeRetried() = runTest(dispatcher) {
        everySuspend { bookings.get("NMS1") } sequentially {
            returns(AppResult.Failure(AppError.Network))
            returns(AppResult.Success(Fixtures.booking(BookingStatus.CONFIRMED)))
        }
        val vm = vm()
        advanceUntilIdle()
        assertEquals(Async.Failure(AppError.Network), vm.state.value.booking)
        assertFalse(vm.state.value.succeeded)

        vm.onAction(PaymentResultAction.Retry)
        assertEquals(Async.Loading, vm.state.value.booking)
        advanceUntilIdle()
        assertTrue(vm.state.value.succeeded)
    }

    @Test
    fun missingShowDetailsStillShowTheBooking() = runTest(dispatcher) {
        everySuspend { shows.seatLayout(any()) } returns AppResult.Failure(AppError.NotFound)
        everySuspend { bookings.get("NMS1") } returns AppResult.Success(Fixtures.booking(BookingStatus.CONFIRMED))
        val vm = vm()
        advanceUntilIdle()
        assertNull(vm.state.value.show)
        assertTrue(vm.state.value.succeeded)
    }
}
