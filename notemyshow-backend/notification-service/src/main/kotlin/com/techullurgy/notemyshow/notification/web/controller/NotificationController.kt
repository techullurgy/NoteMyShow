package com.techullurgy.notemyshow.notification.web.controller

import com.techullurgy.notemyshow.common.dto.ApiResponse
import com.techullurgy.notemyshow.common.events.BookingCompletedEvent
import com.techullurgy.notemyshow.notification.domain.NotificationService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController(private val notificationService: NotificationService) {

    @PostMapping("/send-ticket")
    fun sendTicketNotification(@RequestBody event: BookingCompletedEvent): ResponseEntity<ApiResponse<String>> {
        val msg = notificationService.sendTicketNotification(event)
        return ResponseEntity.ok(ApiResponse(success = true, message = msg, data = "DISPATCHED"))
    }
}
