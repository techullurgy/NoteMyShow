package com.techullurgy.notemyshow.theatre.api

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.CreateScreenRequest
import com.techullurgy.notemyshow.common.dto.CreateTheatreRequest
import com.techullurgy.notemyshow.common.dto.ScreenSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.platform.aop.Audited
import com.techullurgy.notemyshow.platform.security.requireAdmin
import com.techullurgy.notemyshow.theatre.domain.CreateScreenUseCase
import com.techullurgy.notemyshow.theatre.domain.CreateTheatreUseCase
import com.techullurgy.notemyshow.theatre.domain.GeoPoint
import com.techullurgy.notemyshow.theatre.domain.GetScreenUseCase
import com.techullurgy.notemyshow.theatre.domain.GetTheatreUseCase
import com.techullurgy.notemyshow.theatre.domain.ListTheatresUseCase
import com.techullurgy.notemyshow.theatre.domain.Screen
import com.techullurgy.notemyshow.theatre.domain.toSummary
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
class TheatreController(
    private val listTheatres: ListTheatresUseCase,
    private val getTheatre: GetTheatreUseCase,
    private val getScreen: GetScreenUseCase,
    private val createTheatre: CreateTheatreUseCase,
    private val createScreen: CreateScreenUseCase,
) {
    @GetMapping(ApiRoutes.Theatres.ROOT)
    suspend fun list(
        @RequestParam cityId: String,
        @RequestParam(required = false) lat: Double?,
        @RequestParam(required = false) lng: Double?,
    ): List<TheatreSummaryDto> = listTheatres(cityId, if (lat != null && lng != null) GeoPoint(lat, lng) else null)

    @GetMapping(ApiRoutes.Theatres.BY_ID)
    suspend fun details(@PathVariable theatreId: String): TheatreDetailsDto {
        val (theatre, screens) = getTheatre(theatreId)
        return TheatreDetailsDto(theatre.toSummary(), screens.map { it.toSummary() })
    }

    @GetMapping(ApiRoutes.Theatres.SCREEN_LAYOUT)
    suspend fun layout(@PathVariable screenId: String): SeatLayoutResponse = getScreen(screenId).layout

    @Audited("theatre.create")
    @PostMapping(ApiRoutes.Theatres.ROOT)
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun create(@AuthenticationPrincipal jwt: Jwt, @RequestBody body: CreateTheatreRequest): TheatreSummaryDto {
        jwt.requireAdmin()
        return createTheatre(body).toSummary()
    }

    @Audited("screen.create")
    @PostMapping(ApiRoutes.Theatres.SCREENS)
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun createScreen(@AuthenticationPrincipal jwt: Jwt, @RequestBody body: CreateScreenRequest): ScreenSummaryDto {
        jwt.requireAdmin()
        return createScreen(body).toSummary()
    }

    private fun Screen.toSummary() = ScreenSummaryDto(id, theatreId, name, format, totalSeats)
}
