package com.techullurgy.notemyshow.theatre

import com.techullurgy.notemyshow.common.dto.CreateTheatreRequest
import com.techullurgy.notemyshow.common.dto.ScreenSeatGrid
import com.techullurgy.notemyshow.common.dto.SeatLayoutItem
import com.techullurgy.notemyshow.common.dto.TheatreDto
import com.techullurgy.notemyshow.theatre.domain.TheatreService
import com.techullurgy.notemyshow.theatre.infrastructure.persistence.ScreenMongoRepository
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
class TheatreControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var theatreService: TheatreService

    @MockitoBean
    private lateinit var screenMongoRepository: ScreenMongoRepository

    @Test
    fun `createTheatre returns 200 OK with TheatreDto`() {
        val dto = TheatreDto("th_2001", "PVR Cinemas", "New York", "Broadway 123", 4)
        val dummyReq = CreateTheatreRequest("PVR Cinemas", "New York", "Broadway 123", 4)
        `when`(theatreService.createTheatre(any(CreateTheatreRequest::class.java) ?: dummyReq)).thenReturn(dto)

        mockMvc.perform(
            post("/api/v1/theatres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"PVR Cinemas","city":"New York","address":"Broadway 123","totalScreens":4}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.name").value("PVR Cinemas"))
    }

    @Test
    fun `getScreenSeatLayout returns 200 OK with ScreenSeatGrid`() {
        val seats = listOf(
            SeatLayoutItem(seatNumber = "A1", rowName = "A", columnNumber = 1, gridRow = 0, gridColumn = 0, isAisleSpace = false, category = "VIP", priceMultiplier = 2.0)
        )
        val grid = ScreenSeatGrid("scr_101", 1, 1, 1, seats)
        `when`(theatreService.getScreenSeatLayout("scr_101")).thenReturn(grid)

        mockMvc.perform(get("/api/v1/theatres/th_2001/screens/scr_101/layout"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.screenId").value("scr_101"))
            .andExpect(jsonPath("$.data.seats[0].seatNumber").value("A1"))
    }
}
