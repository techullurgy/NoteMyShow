package com.techullurgy.notemyshow.feature.booking.data

import com.techullurgy.notemyshow.common.core.BookingPricing
import com.techullurgy.notemyshow.common.core.SeatLayoutRules
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.common.dto.ShowAvailability
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.getOrNull
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoSchedule
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoSeatLedger
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoShowRepository
import com.techullurgy.notemyshow.testutil.FakeClock
import com.techullurgy.notemyshow.testutil.FakeSessionStore
import com.techullurgy.notemyshow.testutil.TestData
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.time.Duration.Companion.minutes

class DemoBookingRepositoryTest {
    private val ledger = DemoSeatLedger()
    private val shows = DemoShowRepository(ledger)
    private val clock = FakeClock()
    private val repo = DemoBookingRepository(shows, ledger, FakeSessionStore(TestData.session), clock)
    private val showId = TestData.theatres.asSequence()
        .flatMap { DemoSchedule.showsFor(it.id, LocalDate(2026, 12, 5)) }
        .first { it.availability == ShowAvailability.AVAILABLE }.id

    private suspend fun freeSeats(count: Int): List<String> =
        SeatLayoutRules.seats(shows.seatLayout(showId).getOrNull()!!.layout.layout)
            .filter { it.state == SeatState.Available }.take(count).map { it.name }

    private suspend fun pending(seats: List<String>): BookingDto = repo.create(showId, seats).getOrNull()!!

    @Test
    fun createHoldsSeatsAndPricesLikeTheServer() = runTest {
        val seats = freeSeats(2)
        val booking = pending(seats)
        val layout = shows.seatLayout(showId).getOrNull()!!.layout

        assertEquals(BookingStatus.PENDING_PAYMENT, booking.status)
        assertEquals(TestData.user.id, booking.userId)
        assertEquals(seats, booking.seats)
        assertEquals(BookingPricing.breakdown(SeatLayoutRules.priceOf(seats, layout.layout, layout.sections), 2), booking.price)
        assertEquals(clock.current + 8.minutes, booking.holdExpiresAt)
        assertEquals("pi_demo_${booking.id}", assertNotNull(booking.payment).paymentIntentId)
    }

    @Test
    fun guestsGetAGuestUserId() = runTest {
        val guest = DemoBookingRepository(shows, ledger, FakeSessionStore(), clock)
        assertEquals("guest", guest.create(showId, freeSeats(1)).getOrNull()!!.userId)
    }

    @Test
    fun takenOrUnknownSeatsAreRefused() = runTest {
        val seats = freeSeats(1)
        ledger.book(showId, seats)
        assertEquals(AppResult.Failure(AppError.SeatsUnavailable(seats + "Z99")), repo.create(showId, seats + "Z99"))
    }

    @Test
    fun unknownShowIsNotFound() = runTest {
        assertEquals(AppResult.Failure(AppError.NotFound), repo.create("nope", listOf("A1")))
    }

    @Test
    fun bookingIdsAreUnique() = runTest {
        assertEquals(2, setOf(pending(freeSeats(1)).id, pending(freeSeats(1)).id).size)
    }

    @Test
    fun getReturnsTheBookingAndExpiresItLazily() = runTest {
        val booking = pending(freeSeats(1))
        assertEquals(booking, repo.get(booking.id).getOrNull())

        clock.advance(9.minutes)
        assertEquals(BookingStatus.EXPIRED, repo.get(booking.id).getOrNull()?.status)
        assertEquals(AppResult.Failure(AppError.NotFound), repo.get("missing"))
    }

    @Test
    fun successfulPaymentConfirmsAndBooksTheSeats() = runTest {
        val booking = pending(freeSeats(2))
        assertEquals(AppResult.Success(Unit), repo.settle(booking.payment!!.paymentIntentId, succeeded = true))

        assertEquals(BookingStatus.CONFIRMED, repo.get(booking.id).getOrNull()?.status)
        assertEquals(booking.seats.toSet(), ledger.booked(showId))
    }

    @Test
    fun declinedPaymentFailsWithoutBookingSeats() = runTest {
        val booking = pending(freeSeats(1))
        repo.settle(booking.payment!!.paymentIntentId, succeeded = false)

        val failed = repo.get(booking.id).getOrNull()!!
        assertEquals(BookingStatus.FAILED, failed.status)
        assertEquals("Your bank declined the payment", failed.failureReason)
        assertEquals(emptySet(), ledger.booked(showId))
    }

    @Test
    fun replayedOutcomesAreIgnored() = runTest {
        val booking = pending(freeSeats(1))
        repo.settle(booking.payment!!.paymentIntentId, succeeded = true)
        repo.settle(booking.payment!!.paymentIntentId, succeeded = false)
        assertEquals(BookingStatus.CONFIRMED, repo.get(booking.id).getOrNull()?.status)
    }

    @Test
    fun unknownPaymentIntentIsNotFound() = runTest {
        assertEquals(AppResult.Failure(AppError.NotFound), repo.settle("pi_nope", succeeded = true))
    }

    @Test
    fun secondPaymentForTheSameSeatsIsRefundedNotDoubleBooked() = runTest {
        val seats = freeSeats(2)
        val first = pending(seats)
        val second = pending(seats)

        repo.settle(first.payment!!.paymentIntentId, succeeded = true)
        repo.settle(second.payment!!.paymentIntentId, succeeded = true)

        assertEquals(BookingStatus.CONFIRMED, repo.get(first.id).getOrNull()?.status)
        val loser = repo.get(second.id).getOrNull()!!
        assertEquals(BookingStatus.FAILED, loser.status)
        assertEquals("Those seats were just taken. Your payment will be refunded.", loser.failureReason)
    }

    @Test
    fun cancellingAPendingBookingMarksItCancelled() = runTest {
        val booking = pending(freeSeats(1))
        val cancelled = repo.cancel(booking.id).getOrNull()!!

        assertEquals(BookingStatus.CANCELLED, cancelled.status)
        assertEquals("Payment was not completed", cancelled.failureReason)
        assertEquals(cancelled, repo.get(booking.id).getOrNull())
    }

    @Test
    fun cancellingASettledBookingChangesNothing() = runTest {
        val booking = pending(freeSeats(1))
        repo.settle(booking.payment!!.paymentIntentId, succeeded = true)

        assertEquals(BookingStatus.CONFIRMED, repo.cancel(booking.id).getOrNull()?.status)
        assertEquals(BookingStatus.CONFIRMED, repo.get(booking.id).getOrNull()?.status)
        assertEquals(AppResult.Failure(AppError.NotFound), repo.cancel("missing"))
    }
}
