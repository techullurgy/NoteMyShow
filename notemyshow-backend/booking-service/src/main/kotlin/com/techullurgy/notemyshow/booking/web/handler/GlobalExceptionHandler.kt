package com.techullurgy.notemyshow.booking.web.handler

import com.techullurgy.notemyshow.common.dto.ApiResponse
import com.techullurgy.notemyshow.common.exception.BookingFailedException
import com.techullurgy.notemyshow.common.exception.DomainException
import com.techullurgy.notemyshow.common.exception.PaymentFailedException
import com.techullurgy.notemyshow.common.exception.ResourceNotFoundException
import com.techullurgy.notemyshow.common.exception.SeatLockException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFound(e: ResourceNotFoundException): ResponseEntity<ApiResponse<String>> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse(success = false, message = e.message ?: "Resource not found"))
    }

    @ExceptionHandler(SeatLockException::class)
    fun handleSeatLockException(e: SeatLockException): ResponseEntity<ApiResponse<String>> {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ApiResponse(success = false, message = e.message ?: "Seats could not be locked"))
    }

    @ExceptionHandler(PaymentFailedException::class)
    fun handlePaymentFailedException(e: PaymentFailedException): ResponseEntity<ApiResponse<String>> {
        return ResponseEntity
            .status(HttpStatus.PAYMENT_REQUIRED)
            .body(ApiResponse(success = false, message = e.message ?: "Payment processing failed"))
    }

    @ExceptionHandler(BookingFailedException::class)
    fun handleBookingFailedException(e: BookingFailedException): ResponseEntity<ApiResponse<String>> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse(success = false, message = e.message ?: "Booking processing failed"))
    }

    @ExceptionHandler(DomainException::class)
    fun handleDomainException(e: DomainException): ResponseEntity<ApiResponse<String>> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse(success = false, message = e.message ?: "Domain validation error"))
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(e: Exception): ResponseEntity<ApiResponse<String>> {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse(success = false, message = e.message ?: "An unexpected error occurred"))
    }
}
