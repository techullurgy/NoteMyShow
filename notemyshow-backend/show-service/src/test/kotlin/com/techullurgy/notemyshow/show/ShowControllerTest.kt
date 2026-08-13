package com.techullurgy.notemyshow.show

import com.techullurgy.notemyshow.common.dto.CreateShowRequest
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.common.dto.ShowSeatItemDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.events.LockSeatsCommand
import com.techullurgy.notemyshow.common.events.SeatLockedEvent
import com.techullurgy.notemyshow.show.domain.ShowService
import com.techullurgy.notemyshow.show.infrastructure.cache.RedisSeatLockAdapter
import com.techullurgy.notemyshow.show.infrastructure.persistence.ShowSeatLayoutMongoRepository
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
class ShowControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var showService: ShowService

    @MockitoBean
    private lateinit var redisSeatLockAdapter: RedisSeatLockAdapter

    @MockitoBean
    private lateinit var showSeatLayoutMongoRepository: ShowSeatLayoutMongoRepository

    @Test
    fun `createShow returns 200 OK with ShowDto`() {
        val dto = ShowDto("sh_3001", "mov_1001", "th_2001", "scr_101", "2026-08-12T19:00:00Z", 15.0)
        val dummyReq = CreateShowRequest("mov_1001", "th_2001", "scr_101", "2026-08-12T19:00:00Z", 15.0)
        `when`(showService.createShow(any(CreateShowRequest::class.java) ?: dummyReq)).thenReturn(dto)

        mockMvc.perform(
            post("/api/v1/shows")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"movieId":"mov_1001","theatreId":"th_2001","screenId":"scr_101","startTime":"2026-08-12T19:00:00Z","ticketPrice":15.0}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.id").value("sh_3001"))
    }

    @Test
    fun `getShowSeatLayout returns 200 OK with ShowSeatLayoutDto`() {
        val seats = listOf(
            ShowSeatItemDto(seatNumber = "A1", rowName = "A", columnNumber = 1, gridRow = 0, gridColumn = 0, category = "VIP", price = 22.5, status = "AVAILABLE")
        )
        val layout = ShowSeatLayoutDto("sh_3001", "mov_1001", "th_2001", "scr_101", seats)
        `when`(showService.getShowSeatLayout("sh_3001")).thenReturn(layout)

        mockMvc.perform(get("/api/v1/shows/sh_3001/seat-layout"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.showId").value("sh_3001"))
            .andExpect(jsonPath("$.data.seats[0].seatNumber").value("A1"))
    }

    @Test
    fun `getShowsForMovie returns 200 OK with list of shows`() {
        val list = listOf(ShowDto("sh_3001", "mov_1001", "th_2001", "scr_101", "2026-08-12T19:00:00Z", 15.0))
        `when`(showService.getShowsForMovie("mov_1001")).thenReturn(list)

        mockMvc.perform(get("/api/v1/shows/movie/mov_1001"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data[0].id").value("sh_3001"))
    }

    @Test
    fun `lockSeats returns 200 OK with SeatLockedEvent`() {
        val event = SeatLockedEvent("bk_5001", "sh_3001", listOf("A1", "A2"))
        val dummyCmd = LockSeatsCommand("bk_5001", "sh_3001", listOf("A1", "A2"))
        `when`(showService.lockSeats(any(LockSeatsCommand::class.java) ?: dummyCmd)).thenReturn(event)

        mockMvc.perform(
            post("/api/v1/shows/lock-seats")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"bookingId":"bk_5001","showId":"sh_3001","seatNumbers":["A1","A2"]}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.bookingId").value("bk_5001"))
    }
}
