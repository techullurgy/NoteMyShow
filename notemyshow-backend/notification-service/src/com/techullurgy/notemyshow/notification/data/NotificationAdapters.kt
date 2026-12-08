package com.techullurgy.notemyshow.notification.data

import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.notification.domain.DeliveryLog
import com.techullurgy.notemyshow.notification.domain.DeliveryRecord
import com.techullurgy.notemyshow.notification.domain.Message
import com.techullurgy.notemyshow.notification.domain.NotificationSender
import kotlinx.coroutines.reactor.awaitSingle
import org.slf4j.LoggerFactory
import org.springframework.data.cassandra.core.ReactiveCassandraTemplate
import org.springframework.data.cassandra.core.mapping.PrimaryKey
import org.springframework.data.cassandra.core.mapping.Table
import kotlin.time.toJavaInstant
import java.time.Instant as JavaInstant

/**
 * Development sender: writes messages to the log (that is where local OTP codes show up).
 * Swap in an SMS gateway / SMTP implementation of [NotificationSender] for production.
 */
class LoggingNotificationSender(override val channel: OtpChannel) : NotificationSender {
    private val log = LoggerFactory.getLogger("notifications.${channel.name.lowercase()}")

    override suspend fun send(destination: String, message: Message) {
        log.info("to={} subject=\"{}\" body=\"{}\"", destination, message.subject, message.body)
    }
}

@Table("deliveries")
data class DeliveryRow(
    @PrimaryKey val id: String,
    val userId: String?,
    val channel: String,
    val destination: String,
    val template: String,
    val createdAt: JavaInstant,
    val delivered: Boolean,
    val error: String?,
)

class CassandraDeliveryLog(private val cassandra: ReactiveCassandraTemplate) : DeliveryLog {
    override suspend fun record(record: DeliveryRecord) {
        cassandra.insert(
            DeliveryRow(
                record.id, record.userId, record.channel.name, record.destination, record.template.name,
                record.createdAt.toJavaInstant(), record.delivered, record.error,
            ),
        ).awaitSingle()
    }
}
