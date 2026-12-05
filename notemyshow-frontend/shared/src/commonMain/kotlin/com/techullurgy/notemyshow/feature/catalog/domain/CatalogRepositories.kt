package com.techullurgy.notemyshow.feature.catalog.domain

import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.common.dto.MovieShowsDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.common.dto.TheatreShowsDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.result.AppResult
import kotlinx.datetime.LocalDate

/* Narrow, role-based repository contracts (Interface Segregation): screens depend only on what they read. */

interface CityRepository {
    suspend fun cities(): AppResult<List<CityDto>>
}

interface MovieRepository {
    suspend fun nowShowing(cityId: String): AppResult<List<MovieSummaryDto>>
    suspend fun details(movieId: String): AppResult<MovieDetailsDto>
}

interface TheatreRepository {
    suspend fun theatres(cityId: String): AppResult<List<TheatreSummaryDto>>
    suspend fun details(theatreId: String): AppResult<TheatreDetailsDto>
}

interface ShowRepository {
    suspend fun showsForMovie(movieId: String, cityId: String, date: LocalDate): AppResult<List<TheatreShowsDto>>
    suspend fun showsForTheatre(theatreId: String, date: LocalDate): AppResult<List<MovieShowsDto>>
    suspend fun seatLayout(showId: String): AppResult<ShowSeatLayoutDto>
}
