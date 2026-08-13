package com.techullurgy.notemyshow.notification.domain

import com.techullurgy.notemyshow.common.events.BookingCompletedEvent
import org.springframework.stereotype.Service

@Service
class NotificationService {

    fun sendTicketNotification(event: BookingCompletedEvent): String {
        return "Ticket Confirmation SMS & Email sent to user ${event.userId} for booking ${event.bookingId} (${event.movieTitle})"
    }
}
