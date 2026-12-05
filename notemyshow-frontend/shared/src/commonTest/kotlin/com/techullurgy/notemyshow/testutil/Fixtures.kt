package com.techullurgy.notemyshow.testutil

import com.techullurgy.notemyshow.common.core.BookingPricing
import com.techullurgy.notemyshow.common.core.SeatLayoutCell
import com.techullurgy.notemyshow.common.core.SeatSection
import com.techullurgy.notemyshow.common.core.SeatState
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.common.dto.ShowAvailability
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

object Fixtures {
    val now: Instant = Instant.parse("2026-12-05T10:00:00Z")

    /** One row "A" of 6 seats with an aisle at col 3; A2 is booked. */
    val row: List<SeatLayoutCell> = listOf(
        seat(0, 0, "A1"), seat(0, 1, "A2", SeatState.Booked), seat(0, 2, "A3"),
        SeatLayoutCell.EmptySpace(0, 3),
        seat(0, 4, "A4"), seat(0, 5, "A5"), seat(0, 6, "A6"),
    )

    fun seat(row: Int, col: Int, name: String, state: SeatState = SeatState.Available) =
        SeatLayoutCell.Seat(row, col, name, 0, state)

    val show = ShowDto(
        id = "show-1", movieId = "m1", theatreId = "t1", screenId = "s1", screenName = "Screen 1",
        startsAt = now + 120.minutes, format = "2D", language = "Tamil",
        minPriceMinor = 20000, currency = "INR", availability = ShowAvailability.AVAILABLE,
    )

    val layout = ShowSeatLayoutDto(
        show = show,
        maxSelectableSeats = 10,
        layout = SeatLayoutResponse(1, 7, row, listOf(SeatSection("classic", "Classic", 20000, 0, 0))),
    )

    fun booking(status: BookingStatus = BookingStatus.PENDING_PAYMENT, seats: List<String> = listOf("A4", "A5")) = BookingDto(
        id = "NMS1",
        userId = "u1",
        showId = show.id,
        seats = seats,
        price = BookingPricing.breakdown(20000L * seats.size, seats.size),
        status = status,
        createdAt = now,
        holdExpiresAt = now + 8.minutes,
        payment = PaymentInitDto("pi_1", "secret", "pk_test"),
    )

    val emailChallenge = OtpChallenge(
        challengeId = "c1", channel = OtpChannel.EMAIL, purpose = OtpPurpose.EMAIL_VERIFICATION,
        maskedDestination = "a***@example.com", codeLength = 6, expiresInSeconds = 300, resendAfterSeconds = 30,
    )
}
