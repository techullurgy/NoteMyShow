package com.techullurgy.notemyshow.feature.catalog.presentation

import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.catalog.domain.GetBookableDatesUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.MovieRepository
import com.techullurgy.notemyshow.feature.catalog.domain.ObserveSelectedCityUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.feature.catalog.domain.TheatreRepository
import com.techullurgy.notemyshow.feature.catalog.presentation.common.DatedShowsAction
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieDetailsAction
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieDetailsViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieTab
import com.techullurgy.notemyshow.feature.catalog.presentation.showpicker.ShowPickerViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails.TheatreInfoViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails.TheatreShowsViewModel
import com.techullurgy.notemyshow.testutil.FakeClock
import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import com.techullurgy.notemyshow.testutil.TestData
import com.techullurgy.notemyshow.testutil.preferences
import dev.mokkery.answering.returns
import dev.mokkery.answering.sequentially
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class MovieDetailsViewModelTest : MainDispatcherTest() {
    private val details: MovieDetailsDto = SampleCatalog.movieDetails(TestData.movie.id)!!
    private val movies = mock<MovieRepository>()

    @Test
    fun loadsTabsAndRetries() = runTest(dispatcher) {
        everySuspend { movies.details(TestData.movie.id) } sequentially {
            returns(AppResult.Failure(AppError.NotFound))
            returns(AppResult.Success(details))
        }
        val vm = MovieDetailsViewModel(TestData.movie.id, movies)
        assertEquals(Async.Loading, vm.state.value.movie)
        advanceUntilIdle()
        assertEquals(Async.Failure(AppError.NotFound), vm.state.value.movie)

        vm.onAction(MovieDetailsAction.Retry)
        advanceUntilIdle()
        assertEquals(Async.Success(details), vm.state.value.movie)

        assertEquals(MovieTab.About, vm.state.value.tab)
        vm.onAction(MovieDetailsAction.SelectTab(MovieTab.Cast))
        assertEquals(MovieTab.Cast, vm.state.value.tab)
    }
}

class TheatreViewModelsTest : MainDispatcherTest() {
    private val clock = FakeClock()
    private val dates = GetBookableDatesUseCase(clock)
    private val shows = mock<ShowRepository> {
        everySuspend { showsForTheatre(any(), any()) } returns AppResult.Success(emptyList())
        everySuspend { showsForMovie(any(), any(), any()) } returns AppResult.Success(emptyList())
    }

    @Test
    fun theatreInfoLoadsAndRetries() = runTest(dispatcher) {
        val details = TheatreDetailsDto(TestData.theatre, SampleCatalog.screens(TestData.theatre.id))
        val theatres = mock<TheatreRepository> {
            everySuspend { details(any()) } sequentially {
                returns(AppResult.Failure(AppError.Network))
                returns(AppResult.Success(details))
            }
        }
        val vm = TheatreInfoViewModel(TestData.theatre.id, theatres)
        advanceUntilIdle()
        assertEquals(Async.Failure(AppError.Network), vm.state.value)

        vm.retry()
        assertEquals(Async.Loading, vm.state.value)
        advanceUntilIdle()
        assertEquals(Async.Success(details), vm.state.value)
    }

    @Test
    fun theatreShowsStartTodayAndReloadOnlyForANewDate() = runTest(dispatcher) {
        val vm = TheatreShowsViewModel("t1", shows, dates)
        advanceUntilIdle()
        val today = clock.today()
        assertEquals(7, vm.state.value.dates.size)
        assertEquals(today, vm.state.value.selectedDate)
        assertEquals(Async.Success(emptyList()), vm.state.value.items)

        vm.onAction(DatedShowsAction.SelectDate(today))
        advanceUntilIdle()
        verifySuspend(exactly(1)) { shows.showsForTheatre("t1", today) }

        val tomorrow = vm.state.value.dates[1]
        vm.onAction(DatedShowsAction.SelectDate(tomorrow))
        assertEquals(Async.Loading, vm.state.value.items)
        advanceUntilIdle()
        verifySuspend(exactly(1)) { shows.showsForTheatre("t1", tomorrow) }
    }

    @Test
    fun switchingDatesQuicklyKeepsOnlyTheLatestAnswer() = runTest(dispatcher) {
        val vm = TheatreShowsViewModel("t1", shows, dates)
        val dayAfter = vm.state.value.dates[2]
        everySuspend { shows.showsForTheatre("t1", dayAfter) } returns AppResult.Failure(AppError.Network)
        vm.onAction(DatedShowsAction.SelectDate(vm.state.value.dates[1]))
        vm.onAction(DatedShowsAction.SelectDate(dayAfter))
        advanceUntilIdle()

        assertEquals(dayAfter, vm.state.value.selectedDate)
        assertEquals(Async.Failure(AppError.Network), vm.state.value.items)

        everySuspend { shows.showsForTheatre("t1", dayAfter) } returns AppResult.Success(emptyList())
        vm.onAction(DatedShowsAction.Retry)
        advanceUntilIdle()
        assertEquals(Async.Success(emptyList()), vm.state.value.items)
    }

    @Test
    fun showPickerQueriesTheSelectedCity() = runTest(dispatcher) {
        ShowPickerViewModel("m1", ObserveSelectedCityUseCase(preferences("mumbai")), shows, dates)
        advanceUntilIdle()
        verifySuspend { shows.showsForMovie("m1", "mumbai", clock.today()) }
    }
}
