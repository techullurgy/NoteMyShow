package com.techullurgy.notemyshow.notification.api

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.NotificationCommand
import com.techullurgy.notemyshow.notification.domain.SendNotificationUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class InternalNotificationController(private val send: SendNotificationUseCase) {

    @PostMapping(ApiRoutes.Internal.NOTIFICATIONS)
    suspend fun send(@RequestBody command: NotificationCommand): ResponseEntity<Unit> {
        send.invoke(command)
        return ResponseEntity.accepted().build()
    }
}
