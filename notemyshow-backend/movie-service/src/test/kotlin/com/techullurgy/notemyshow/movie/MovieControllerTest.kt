package com.techullurgy.notemyshow.movie

import com.techullurgy.notemyshow.movie.domain.MovieService
import com.techullurgy.notemyshow.common.dto.CreateMovieRequest
import com.techullurgy.notemyshow.common.dto.MovieDto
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
class MovieControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var movieService: MovieService

    @Test
    fun `createMovie returns 200 OK with MovieDto`() {
        val dto = MovieDto("mov_1001", "Inception", "Sci-Fi", "English", 148, 8.8)
        val dummyReq = CreateMovieRequest("Inception", "Sci-Fi", "English", 148, 8.8)
        `when`(movieService.createMovie(any(CreateMovieRequest::class.java) ?: dummyReq)).thenReturn(dto)

        mockMvc.perform(
            post("/api/v1/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"Inception","genre":"Sci-Fi","language":"English","durationMinutes":148,"rating":8.8}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.id").value("mov_1001"))
            .andExpect(jsonPath("$.data.title").value("Inception"))
    }

    @Test
    fun `getAllMovies returns 200 OK with list of movies`() {
        val list = listOf(MovieDto("mov_1001", "Inception", "Sci-Fi", "English", 148, 8.8))
        `when`(movieService.getAllMovies()).thenReturn(list)

        mockMvc.perform(get("/api/v1/movies"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data[0].title").value("Inception"))
    }
}

