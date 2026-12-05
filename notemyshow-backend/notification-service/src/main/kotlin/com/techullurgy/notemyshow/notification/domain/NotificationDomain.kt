package com.techullurgy.notemyshow.notification.domain

import com.techullurgy.notemyshow.common.dto.NotificationCommand
import com.techullurgy.notemyshow.common.dto.NotificationTemplate
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.platform.error.ensure
import kotlin.time.Clock
import kotlin.time.Instant

data class Message(val subject: String, val body: String)

data class DeliveryRecord(
    val id: String,
    val userId: String?,
    val channel: OtpChannel,
    val destination: String,
    val template: NotificationTemplate,
    val createdAt: Instant,
    val delivered: Boolean,
    val error: String?,
)

/** Delivers a rendered message over one channel (SMS gateway, SMTP, push...). */
interface NotificationSender {
    val channel: OtpChannel
    suspend fun send(destination: String, message: Message)
}

fun interface DeliveryLog {
    suspend fun record(record: DeliveryRecord)
}

/** Pure rendering: templates never leak into adapters. */
object MessageRenderer {
    fun render(template: NotificationTemplate, params: Map<String, String>): Message = when (template) {
        NotificationTemplate.OTP_CODE -> Message(
            "Your NoteMyShow code",
            "${params["code"]} is your NoteMyShow verification code. It expires in ${params["minutes"] ?: "5"} minutes. Never share it.",
        )
        NotificationTemplate.BOOKING_CONFIRMED -> Message(
            "Booking ${params["bookingId"]} confirmed",
            "You're all set! Seats ${params["seats"]} are booked. Amount paid: ${params["amount"]}. Booking ID ${params["bookingId"]}.",
        )
        NotificationTemplate.BOOKING_FAILED -> Message(
            "Booking ${params["bookingId"]} could not be completed",
            "We couldn't confirm seats ${params["seats"]}. ${params["reason"].orEmpty()}".trim(),
        )
    }
}

class SendNotificationUseCase(
    senders: List<NotificationSender>,
    private val log: DeliveryLog,
    private val clock: Clock,
    private val ids: () -> String,
) {
    private val byChannel = senders.associateBy { it.channel }

    /** Delivery failures are recorded, not thrown: callers treat notifications as best effort. */
    suspend operator fun invoke(command: NotificationCommand): DeliveryRecord {
        ensure(command.destination.isNotBlank(), "destination") { "Destination is required" }
        val sender = byChannel[command.channel]
        val error = if (sender == null) {
            "No sender for ${command.channel}"
        } else {
            runCatching { sender.send(command.destination, MessageRenderer.render(command.template, command.params)) }
                .exceptionOrNull()?.message
        }
        val record = DeliveryRecord(
            ids(), command.userId, command.channel, command.destination, command.template, clock.now(), error == null, error,
        )
        log.record(record)
        return record
    }
}
