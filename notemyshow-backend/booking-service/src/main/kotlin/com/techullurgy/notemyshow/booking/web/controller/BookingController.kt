package com.techullurgy.notemyshow.booking.web.controller

import com.techullurgy.notemyshow.booking.domain.BookingService
import com.techullurgy.notemyshow.common.dto.ApiResponse
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.CreateBookingRequest
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/bookings")
class BookingController(private val bookingService: BookingService) {

    @PostMapping
    fun createBooking(@RequestBody request: CreateBookingRequest): ResponseEntity<ApiResponse<BookingDto>> {
        val dto = bookingService.createBooking(request)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Booking created via Live RestClient SAGA Orchestration", data = dto))
    }

    @GetMapping("/{id}")
    fun getBooking(@PathVariable id: String): ResponseEntity<ApiResponse<BookingDto>> {
        val dto = bookingService.getBooking(id)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Booking details retrieved", data = dto))
    }

    @GetMapping("/user/{userId}")
    fun getBookingsByUserId(@PathVariable userId: String): ResponseEntity<ApiResponse<List<BookingDto>>> {
        val list = bookingService.getBookingsByUserId(userId)
        return ResponseEntity.ok(ApiResponse(success = true, message = "User bookings retrieved", data = list))
    }
}

