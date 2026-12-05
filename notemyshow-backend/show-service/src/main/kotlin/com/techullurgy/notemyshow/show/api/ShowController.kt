package com.techullurgy.notemyshow.show.api

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.CreateShowRequest
import com.techullurgy.notemyshow.common.dto.MovieShowsDto
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.dto.TheatreShowsDto
import com.techullurgy.notemyshow.platform.aop.Audited
import com.techullurgy.notemyshow.platform.security.requireAdmin
import com.techullurgy.notemyshow.show.domain.CreateShowUseCase
import com.techullurgy.notemyshow.show.domain.GetSeatLayoutUseCase
import com.techullurgy.notemyshow.show.domain.ShowsForMovieUseCase
import com.techullurgy.notemyshow.show.domain.ShowsForTheatreUseCase
import com.techullurgy.notemyshow.show.domain.toDto
import kotlinx.datetime.LocalDate
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class ShowController(
    private val showsForMovie: ShowsForMovieUseCase,
    private val showsForTheatre: ShowsForTheatreUseCase,
    private val seatLayout: GetSeatLayoutUseCase,
    private val createShow: CreateShowUseCase,
) {
    @GetMapping(ApiRoutes.Shows.FOR_MOVIE)
    suspend fun forMovie(@PathVariable movieId: String, @RequestParam cityId: String, @RequestParam date: String): List<TheatreShowsDto> =
        showsForMovie(movieId, cityId, LocalDate.parse(date))

    @GetMapping(ApiRoutes.Shows.FOR_THEATRE)
    suspend fun forTheatre(@PathVariable theatreId: String, @RequestParam date: String): List<MovieShowsDto> =
        showsForTheatre(theatreId, LocalDate.parse(date))

    @GetMapping(ApiRoutes.Shows.SEAT_LAYOUT)
    suspend fun seats(@PathVariable showId: String): ShowSeatLayoutDto = seatLayout(showId)

    @Audited("show.create")
    @PostMapping(ApiRoutes.Shows.ROOT)
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun create(@AuthenticationPrincipal jwt: Jwt, @RequestBody body: CreateShowRequest): ShowDto {
        jwt.requireAdmin()
        return createShow(body).toDto(null)
    }
}
