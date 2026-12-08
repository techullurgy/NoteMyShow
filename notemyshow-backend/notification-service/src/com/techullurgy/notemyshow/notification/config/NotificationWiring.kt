package com.techullurgy.notemyshow.notification.config

import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.notification.data.CassandraDeliveryLog
import com.techullurgy.notemyshow.notification.data.LoggingNotificationSender
import com.techullurgy.notemyshow.notification.domain.DeliveryLog
import com.techullurgy.notemyshow.notification.domain.NotificationSender
import com.techullurgy.notemyshow.notification.domain.SendNotificationUseCase
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.cassandra.core.ReactiveCassandraTemplate
import java.util.UUID
import kotlin.time.Clock

@Configuration(proxyBeanMethods = false)
class NotificationWiring {
    @Bean fun smsSender(): NotificationSender = LoggingNotificationSender(OtpChannel.SMS)
    @Bean fun emailSender(): NotificationSender = LoggingNotificationSender(OtpChannel.EMAIL)
    @Bean fun deliveryLog(cassandra: ReactiveCassandraTemplate): DeliveryLog = CassandraDeliveryLog(cassandra)
    @Bean fun sendNotification(senders: List<NotificationSender>, log: DeliveryLog, clock: Clock) =
        SendNotificationUseCase(senders, log, clock) { UUID.randomUUID().toString() }
}
