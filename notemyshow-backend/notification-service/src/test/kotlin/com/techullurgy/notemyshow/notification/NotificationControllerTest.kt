package com.techullurgy.notemyshow.notification

import com.techullurgy.notemyshow.common.events.BookingCompletedEvent
import com.techullurgy.notemyshow.notification.domain.NotificationService
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class NotificationControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var notificationService: NotificationService

    @Test
    fun `sendTicketNotification returns 200 OK with notification message`() {
        val msg = "Ticket Confirmation SMS & Email sent to user usr_1001 for booking bk_5001 (Inception)"
        val dummyEvent = BookingCompletedEvent("bk_5001", "usr_1001", "Inception", "2026-08-12T19:00:00Z", listOf("A1", "A2"), 60.0)
        `when`(notificationService.sendTicketNotification(any(BookingCompletedEvent::class.java) ?: dummyEvent)).thenReturn(msg)

        mockMvc.perform(
            post("/api/v1/notifications/send-ticket")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"bookingId":"bk_5001","userId":"usr_1001","movieTitle":"Inception","showTime":"2026-08-12T19:00:00Z","seatNumbers":["A1","A2"],"totalAmount":60.0}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value(msg))
            .andExpect(jsonPath("$.data").value("DISPATCHED"))
    }
}

