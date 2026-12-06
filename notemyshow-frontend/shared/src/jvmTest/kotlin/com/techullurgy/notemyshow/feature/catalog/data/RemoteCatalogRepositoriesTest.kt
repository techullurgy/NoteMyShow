package com.techullurgy.notemyshow.feature.catalog.data

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.catalog.data.remote.RemoteCityRepository
import com.techullurgy.notemyshow.feature.catalog.data.remote.RemoteMovieRepository
import com.techullurgy.notemyshow.feature.catalog.data.remote.RemoteShowRepository
import com.techullurgy.notemyshow.feature.catalog.data.remote.RemoteTheatreRepository
import com.techullurgy.notemyshow.testutil.MockHttp
import com.techullurgy.notemyshow.testutil.error
import com.techullurgy.notemyshow.testutil.ok
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class RemoteCatalogRepositoriesTest {
    private val http = MockHttp { ok("[]") }
    private val date = LocalDate(2026, 12, 5)

    private fun assertRequest(path: String, vararg params: Pair<String, String>) {
        assertEquals(path, http.last.url.encodedPath)
        assertEquals(params.toMap(), http.last.url.parameters.entries().associate { it.key to it.value.single() })
    }

    @Test
    fun citiesAndMovies() = runTest {
        assertEquals(AppResult.Success(emptyList()), RemoteCityRepository(http.client).cities())
        assertRequest(ApiRoutes.Cities.ROOT)

        RemoteMovieRepository(http.client).nowShowing("kochi")
        assertRequest(ApiRoutes.Movies.ROOT, "cityId" to "kochi")
    }

    @Test
    fun theatresForACity() = runTest {
        RemoteTheatreRepository(http.client).theatres("mumbai")
        assertRequest(ApiRoutes.Theatres.ROOT, "cityId" to "mumbai")
    }

    @Test
    fun showQueriesCarryCityAndIsoDate() = runTest {
        val shows = RemoteShowRepository(http.client)

        shows.showsForMovie("m1", "kochi", date)
        assertRequest(ApiRoutes.Shows.forMovie("m1"), "cityId" to "kochi", "date" to "2026-12-05")

        shows.showsForTheatre("t1", date)
        assertRequest(ApiRoutes.Shows.forTheatre("t1"), "date" to "2026-12-05")
    }

    @Test
    fun detailEndpointsUseIdsInThePath() = runTest {
        val notFound = MockHttp { error(HttpStatusCode.NotFound) }

        assertEquals(AppResult.Failure(AppError.NotFound), RemoteMovieRepository(notFound.client).details("m1"))
        assertEquals(ApiRoutes.Movies.byId("m1"), notFound.last.url.encodedPath)

        RemoteTheatreRepository(notFound.client).details("t1")
        assertEquals(ApiRoutes.Theatres.byId("t1"), notFound.last.url.encodedPath)

        RemoteShowRepository(notFound.client).seatLayout("a~b")
        assertEquals(ApiRoutes.Shows.seatLayout("a~b"), notFound.last.url.encodedPath)
    }
}
