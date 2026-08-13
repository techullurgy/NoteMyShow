package com.techullurgy.notemyshow.booking

import com.techullurgy.notemyshow.booking.domain.BookingService
import com.techullurgy.notemyshow.booking.infrastructure.client.MovieClient
import com.techullurgy.notemyshow.booking.infrastructure.client.PaymentClient
import com.techullurgy.notemyshow.booking.infrastructure.client.ShowClient
import com.techullurgy.notemyshow.booking.infrastructure.client.UserClient
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.CreateBookingRequest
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class BookingControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var bookingService: BookingService

    @MockitoBean
    private lateinit var userClient: UserClient

    @MockitoBean
    private lateinit var movieClient: MovieClient

    @MockitoBean
    private lateinit var showClient: ShowClient

    @MockitoBean
    private lateinit var paymentClient: PaymentClient

    @Test
    fun `createBooking returns 200 OK with confirmed BookingDto`() {
        val dto = BookingDto("bk_5001", "usr_1001", "sh_3001", listOf("A1", "A2"), 60.0, "CONFIRMED")
        val dummyReq = CreateBookingRequest("usr_1001", "sh_3001", listOf("A1", "A2"), 60.0)
        `when`(bookingService.createBooking(any(CreateBookingRequest::class.java) ?: dummyReq)).thenReturn(dto)

        mockMvc.perform(
            post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"userId":"usr_1001","showId":"sh_3001","seatNumbers":["A1","A2"],"totalAmount":60.0}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.id").value("bk_5001"))
            .andExpect(jsonPath("$.data.status").value("CONFIRMED"))
    }

    @Test
    fun `getBooking returns 200 OK when booking exists`() {
        val dto = BookingDto("bk_5001", "usr_1001", "sh_3001", listOf("A1", "A2"), 60.0, "CONFIRMED")
        `when`(bookingService.getBooking("bk_5001")).thenReturn(dto)

        mockMvc.perform(get("/api/v1/bookings/bk_5001"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.userId").value("usr_1001"))
    }

    @Test
    fun `getBookingsByUserId returns 200 OK with list of user bookings`() {
        val list = listOf(BookingDto("bk_5001", "usr_1001", "sh_3001", listOf("A1", "A2"), 60.0, "CONFIRMED"))
        `when`(bookingService.getBookingsByUserId("usr_1001")).thenReturn(list)

        mockMvc.perform(get("/api/v1/bookings/user/usr_1001"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data[0].id").value("bk_5001"))
    }
}
