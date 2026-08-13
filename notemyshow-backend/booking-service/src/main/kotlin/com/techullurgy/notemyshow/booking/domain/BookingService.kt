package com.techullurgy.notemyshow.booking.domain

import com.techullurgy.notemyshow.booking.infrastructure.client.MovieClient
import com.techullurgy.notemyshow.booking.infrastructure.client.PaymentClient
import com.techullurgy.notemyshow.booking.infrastructure.client.ShowClient
import com.techullurgy.notemyshow.booking.infrastructure.client.UserClient
import com.techullurgy.notemyshow.booking.infrastructure.persistence.BookingEntity
import com.techullurgy.notemyshow.booking.infrastructure.persistence.BookingJpaRepository
import com.techullurgy.notemyshow.booking.infrastructure.persistence.BookingStatus
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.CreateBookingRequest
import com.techullurgy.notemyshow.common.events.InitiatePaymentCommand
import com.techullurgy.notemyshow.common.events.LockSeatsCommand
import com.techullurgy.notemyshow.common.exception.BookingFailedException
import com.techullurgy.notemyshow.common.exception.ResourceNotFoundException
import com.techullurgy.notemyshow.common.exception.SeatLockException
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class BookingService(
    private val repository: BookingJpaRepository,
    private val userClient: UserClient,
    private val movieClient: MovieClient,
    private val showClient: ShowClient,
    private val paymentClient: PaymentClient
) {


    fun createBooking(request: CreateBookingRequest): BookingDto {
        val bookingId = UUID.randomUUID().toString()
        val entity = BookingEntity(
            id = bookingId,
            userId = request.userId,
            showId = request.showId,
            seatNumbers = request.seatNumbers.joinToString(","),
            totalAmount = request.totalAmount,
            status = BookingStatus.PENDING
        )
        val saved = repository.save(entity)

        // Live Inter-Service Validation & SAGA Orchestration
        try {
            // 1. Lock Seats via showClient
            val lockResponse = showClient.lockSeats(LockSeatsCommand(bookingId, request.showId, request.seatNumbers))
            if (lockResponse?.success != true) {
                saved.status = BookingStatus.FAILED
                repository.save(saved)
                throw SeatLockException("Failed to lock seats ${request.seatNumbers} for show ${request.showId}")
            }
            saved.status = BookingStatus.SEATS_LOCKED
            repository.save(saved)

            // 2. Initiate Payment via paymentClient
            val paymentResponse = paymentClient.initiatePayment(InitiatePaymentCommand(bookingId, request.userId, request.totalAmount))
            if (paymentResponse?.success != true) {
                saved.status = BookingStatus.FAILED
                repository.save(saved)
                throw BookingFailedException("Payment failed for booking $bookingId")
            }
            saved.status = BookingStatus.CONFIRMED
            val finalBooking = repository.save(saved)

            return BookingDto(
                id = finalBooking.id,
                userId = finalBooking.userId,
                showId = finalBooking.showId,
                seatNumbers = finalBooking.seatNumbers.split(","),
                totalAmount = finalBooking.totalAmount,
                status = finalBooking.status.name
            )
        } catch (e: Exception) {
            saved.status = BookingStatus.FAILED
            repository.save(saved)
            if (e is SeatLockException || e is BookingFailedException) throw e
            throw BookingFailedException("Booking SAGA execution failed: ${e.message}")
        }
    }

    fun getBooking(id: String): BookingDto {
        val booking = repository.findById(id).orElse(null)
            ?: throw ResourceNotFoundException("Booking with ID $id not found")
        return BookingDto(
            id = booking.id,
            userId = booking.userId,
            showId = booking.showId,
            seatNumbers = booking.seatNumbers.split(","),
            totalAmount = booking.totalAmount,
            status = booking.status.name
        )
    }

    fun getBookingsByUserId(userId: String): List<BookingDto> {
        return repository.findByUserId(userId).map { booking ->
            BookingDto(
                id = booking.id,
                userId = booking.userId,
                showId = booking.showId,
                seatNumbers = booking.seatNumbers.split(","),
                totalAmount = booking.totalAmount,
                status = booking.status.name
            )
        }
    }
}
