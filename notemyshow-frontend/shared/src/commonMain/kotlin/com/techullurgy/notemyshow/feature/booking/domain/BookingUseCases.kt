package com.techullurgy.notemyshow.feature.booking.domain

import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import kotlinx.coroutines.delay

class CreateBookingUseCase(private val repository: BookingRepository) {
    suspend operator fun invoke(showId: String, seats: Collection<String>): AppResult<BookingDto> {
        if (seats.isEmpty()) return AppResult.Failure(AppError.Validation("Select at least one seat", emptyMap()))
        return repository.create(showId, seats.sorted())
    }
}

/**
 * Payment confirmation is webhook driven on the server, so after the sheet completes the
 * client polls until the booking leaves PENDING_PAYMENT (or gives up).
 */
class AwaitBookingConfirmationUseCase(
    private val repository: BookingRepository,
    private val intervalMillis: Long = 1_500,
    private val maxAttempts: Int = 20,
) {
    suspend operator fun invoke(bookingId: String): AppResult<BookingDto> {
        var last: AppResult<BookingDto> = AppResult.Failure(AppError.Unknown("Not started"))
        repeat(maxAttempts) { attempt ->
            last = repository.get(bookingId)
            val booking = (last as? AppResult.Success)?.value
            if (booking != null && booking.status != BookingStatus.PENDING_PAYMENT) return last
            if (attempt < maxAttempts - 1) delay(intervalMillis)
        }
        return last
    }
}

class GetBookingUseCase(private val repository: BookingRepository) {
    suspend operator fun invoke(bookingId: String): AppResult<BookingDto> = repository.get(bookingId)
}

class CancelBookingUseCase(private val repository: BookingRepository) {
    suspend operator fun invoke(bookingId: String): AppResult<BookingDto> = repository.cancel(bookingId)
}
