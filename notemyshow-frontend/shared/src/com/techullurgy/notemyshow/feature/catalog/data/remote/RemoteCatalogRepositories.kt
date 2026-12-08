package com.techullurgy.notemyshow.feature.catalog.data.remote

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.common.dto.MovieShowsDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.common.dto.TheatreShowsDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.network.safeCall
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.catalog.domain.CityRepository
import com.techullurgy.notemyshow.feature.catalog.domain.MovieRepository
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.feature.catalog.domain.TheatreRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.datetime.LocalDate

class RemoteCityRepository(private val http: HttpClient) : CityRepository {
    override suspend fun cities(): AppResult<List<CityDto>> = safeCall { http.get(ApiRoutes.Cities.ROOT) }
}

class RemoteMovieRepository(private val http: HttpClient) : MovieRepository {
    override suspend fun nowShowing(cityId: String): AppResult<List<MovieSummaryDto>> =
        safeCall { http.get(ApiRoutes.Movies.ROOT) { parameter("cityId", cityId) } }

    override suspend fun details(movieId: String): AppResult<MovieDetailsDto> =
        safeCall { http.get(ApiRoutes.Movies.byId(movieId)) }
}

class RemoteTheatreRepository(private val http: HttpClient) : TheatreRepository {
    override suspend fun theatres(cityId: String): AppResult<List<TheatreSummaryDto>> =
        safeCall { http.get(ApiRoutes.Theatres.ROOT) { parameter("cityId", cityId) } }

    override suspend fun details(theatreId: String): AppResult<TheatreDetailsDto> =
        safeCall { http.get(ApiRoutes.Theatres.byId(theatreId)) }
}

class RemoteShowRepository(private val http: HttpClient) : ShowRepository {
    override suspend fun showsForMovie(movieId: String, cityId: String, date: LocalDate): AppResult<List<TheatreShowsDto>> =
        safeCall {
            http.get(ApiRoutes.Shows.forMovie(movieId)) {
                parameter("cityId", cityId)
                parameter("date", date.toString())
            }
        }

    override suspend fun showsForTheatre(theatreId: String, date: LocalDate): AppResult<List<MovieShowsDto>> =
        safeCall { http.get(ApiRoutes.Shows.forTheatre(theatreId)) { parameter("date", date.toString()) } }

    override suspend fun seatLayout(showId: String): AppResult<ShowSeatLayoutDto> =
        safeCall { http.get(ApiRoutes.Shows.seatLayout(showId)) }
}
