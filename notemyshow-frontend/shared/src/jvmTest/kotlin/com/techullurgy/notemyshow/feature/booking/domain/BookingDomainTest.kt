package com.techullurgy.notemyshow.feature.booking.domain

import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.testutil.Fixtures
import dev.mokkery.answering.returns
import dev.mokkery.answering.sequentially
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BookingSessionTest {
    private val shows = mock<ShowRepository>()
    private fun session() = BookingSession("show-1", "Movie", "Cinema", shows)

    @Test
    fun startsEmpty() {
        val session = session()
        assertNull(session.layout.value)
        assertNull(session.booking.value)
    }

    @Test
    fun refreshPublishesTheLayout() = runTest {
        everySuspend { shows.seatLayout("show-1") } returns AppResult.Success(Fixtures.layout)
        val session = session()
        assertEquals(AppResult.Success(Fixtures.layout), session.refreshLayout())
        assertEquals(Fixtures.layout, session.layout.value)
    }

    @Test
    fun failedRefreshKeepsThePreviousLayout() = runTest {
        everySuspend { shows.seatLayout(any()) } sequentially {
            returns(AppResult.Success(Fixtures.layout))
            returns(AppResult.Failure(AppError.Network))
        }
        val session = session()
        session.refreshLayout()
        assertEquals(AppResult.Failure(AppError.Network), session.refreshLayout())
        assertEquals(Fixtures.layout, session.layout.value)
    }

    @Test
    fun layoutOrLoadUsesTheCacheAfterTheFirstLoad() = runTest {
        everySuspend { shows.seatLayout(any()) } returns AppResult.Success(Fixtures.layout)
        val session = session()
        session.layoutOrLoad()
        session.layoutOrLoad()
        verifySuspend(exactly(1)) { shows.seatLayout(any()) }
    }

    @Test
    fun onBookingRemembersTheLatestBooking() {
        val session = session()
        session.onBooking(Fixtures.booking())
        session.onBooking(Fixtures.booking(BookingStatus.CONFIRMED))
        assertEquals(BookingStatus.CONFIRMED, session.booking.value?.status)
    }
}

class BookingUseCasesEdgeTest {
    private val repository = mock<BookingRepository>()

    @Test
    fun getAndCancelDelegateToTheRepository() = runTest {
        everySuspend { repository.get("NMS1") } returns AppResult.Success(Fixtures.booking())
        everySuspend { repository.cancel("NMS1") } returns AppResult.Success(Fixtures.booking(BookingStatus.CANCELLED))

        assertEquals(BookingStatus.PENDING_PAYMENT, (GetBookingUseCase(repository)("NMS1") as AppResult.Success).value.status)
        assertEquals(BookingStatus.CANCELLED, (CancelBookingUseCase(repository)("NMS1") as AppResult.Success).value.status)
    }

    @Test
    fun createPassesServerFailuresThrough() = runTest {
        everySuspend { repository.create(any(), any()) } returns AppResult.Failure(AppError.SeatsUnavailable(listOf("A1")))
        assertEquals(AppResult.Failure(AppError.SeatsUnavailable(listOf("A1"))), CreateBookingUseCase(repository)("s", listOf("A1")))
    }

    @Test
    fun pollingKeepsGoingThroughTransientErrorsAndReturnsTheLastOne() = runTest {
        everySuspend { repository.get(any()) } returns AppResult.Failure(AppError.Network)
        val result = AwaitBookingConfirmationUseCase(repository, intervalMillis = 100, maxAttempts = 3)("NMS1")

        assertEquals(AppResult.Failure(AppError.Network), result)
        verifySuspend(exactly(3)) { repository.get(any()) }
        assertEquals(200, currentTime, "waits between attempts but not after the last one")
    }

    @Test
    fun anyFinalStatusEndsPollingImmediately() = runTest {
        for (status in BookingStatus.entries - BookingStatus.PENDING_PAYMENT) {
            val repo = mock<BookingRepository> { everySuspend { get(any()) } returns AppResult.Success(Fixtures.booking(status)) }
            val result = AwaitBookingConfirmationUseCase(repo, intervalMillis = 100)("NMS1")
            assertEquals(status, (result as AppResult.Success).value.status)
            verifySuspend(exactly(1)) { repo.get(any()) }
        }
    }

    @Test
    fun recoversAfterAnErrorWhenTheServerAnswers() = runTest {
        everySuspend { repository.get(any()) } sequentially {
            returns(AppResult.Failure(AppError.Network))
            returns(AppResult.Success(Fixtures.booking(BookingStatus.FAILED)))
        }
        val result = AwaitBookingConfirmationUseCase(repository, intervalMillis = 10)("NMS1")
        assertEquals(BookingStatus.FAILED, (result as AppResult.Success).value.status)
    }
}
