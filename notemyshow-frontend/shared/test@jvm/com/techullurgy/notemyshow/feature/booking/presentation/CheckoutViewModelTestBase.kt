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

/** Shared wiring for the checkout ViewModel tests: a pending booking, a mocked server and a virtual clock. */
abstract class CheckoutViewModelTestBase : MainDispatcherTest() {
    protected val bookings = mock<BookingRepository> {
        everySuspend { cancel(any()) } returns AppResult.Success(Fixtures.booking(BookingStatus.CANCELLED))
    }
    protected val shows = mock<ShowRepository> { everySuspend { seatLayout(any()) } returns AppResult.Success(Fixtures.layout) }
    protected val session = BookingSession(Fixtures.show.id, "Kite Festival", "Aurora", shows)

    protected fun TestScope.vm() = CheckoutViewModel(
        bookingId = "NMS1",
        session = session,
        getBooking = GetBookingUseCase(bookings),
        awaitConfirmation = AwaitBookingConfirmationUseCase(bookings, intervalMillis = 10, maxAttempts = 2),
        cancelBooking = CancelBookingUseCase(bookings),
        clock = VirtualClock(this),
    )

    protected fun pendingInSession() = session.onBooking(Fixtures.booking())

}
