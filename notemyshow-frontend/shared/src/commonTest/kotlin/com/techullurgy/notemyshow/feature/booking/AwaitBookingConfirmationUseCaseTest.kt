package com.techullurgy.notemyshow.feature.booking

import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.booking.domain.AwaitBookingConfirmationUseCase
import com.techullurgy.notemyshow.feature.booking.domain.BookingRepository
import com.techullurgy.notemyshow.feature.booking.domain.CreateBookingUseCase
import com.techullurgy.notemyshow.testutil.Fixtures
import dev.mokkery.answering.returns
import dev.mokkery.answering.sequentially
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AwaitBookingConfirmationUseCaseTest {
    private val repository = mock<BookingRepository>()

    @Test
    fun pollsUntilBookingLeavesPendingPayment() = runTest {
        everySuspend { repository.get("NMS1") } sequentially {
            returns(AppResult.Success(Fixtures.booking(BookingStatus.PENDING_PAYMENT)))
            returns(AppResult.Success(Fixtures.booking(BookingStatus.PENDING_PAYMENT)))
            returns(AppResult.Success(Fixtures.booking(BookingStatus.CONFIRMED)))
        }
        val result = AwaitBookingConfirmationUseCase(repository, intervalMillis = 10)("NMS1")

        assertEquals(BookingStatus.CONFIRMED, (result as AppResult.Success).value.status)
        verifySuspend(exactly(3)) { repository.get("NMS1") }
    }

    @Test
    fun givesUpAfterMaxAttempts() = runTest {
        everySuspend { repository.get(any()) } returns AppResult.Success(Fixtures.booking())
        val result = AwaitBookingConfirmationUseCase(repository, intervalMillis = 10, maxAttempts = 4)("NMS1")

        assertEquals(BookingStatus.PENDING_PAYMENT, (result as AppResult.Success).value.status)
        verifySuspend(exactly(4)) { repository.get(any()) }
    }

    @Test
    fun createBookingRejectsEmptySelectionWithoutCallingServer() = runTest {
        val result = CreateBookingUseCase(repository)("show-1", emptyList())

        assertIs<AppError.Validation>((result as AppResult.Failure).error)
        verifySuspend(exactly(0)) { repository.create(any(), any()) }
    }

    @Test
    fun createBookingSendsSortedSeats() = runTest {
        everySuspend { repository.create(any(), any()) } returns AppResult.Success(Fixtures.booking())
        CreateBookingUseCase(repository)("show-1", setOf("A5", "A4"))

        verifySuspend { repository.create("show-1", listOf("A4", "A5")) }
    }
}
