package com.techullurgy.notemyshow.movie.api

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.UpsertMovieRequest
import com.techullurgy.notemyshow.movie.domain.GetMovieUseCase
import com.techullurgy.notemyshow.movie.domain.ListNowShowingUseCase
import com.techullurgy.notemyshow.movie.domain.Movie
import com.techullurgy.notemyshow.movie.domain.UpsertMovieUseCase
import com.techullurgy.notemyshow.platform.aop.Audited
import com.techullurgy.notemyshow.platform.security.requireAdmin
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class MovieController(
    private val nowShowing: ListNowShowingUseCase,
    private val getMovie: GetMovieUseCase,
    private val upsertMovie: UpsertMovieUseCase,
) {
    @GetMapping(ApiRoutes.Movies.ROOT)
    suspend fun list(@RequestParam cityId: String): List<MovieSummaryDto> = nowShowing(cityId)

    @GetMapping(ApiRoutes.Movies.BY_ID)
    suspend fun details(@PathVariable movieId: String): MovieDetailsDto = getMovie(movieId).toDetails()

    @Audited("movie.create")
    @PostMapping(ApiRoutes.Movies.ROOT)
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun create(@AuthenticationPrincipal jwt: Jwt, @RequestBody body: UpsertMovieRequest): MovieDetailsDto {
        jwt.requireAdmin()
        return upsertMovie(null, body).toDetails()
    }

    @Audited("movie.update")
    @PutMapping(ApiRoutes.Movies.BY_ID)
    suspend fun update(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable movieId: String,
        @RequestBody body: UpsertMovieRequest,
    ): MovieDetailsDto {
        jwt.requireAdmin()
        return upsertMovie(movieId, body).toDetails()
    }

    private fun Movie.toDetails() = MovieDetailsDto(summary, synopsis, cast, crew, trailerUrl)
}
