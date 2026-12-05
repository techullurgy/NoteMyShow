package com.techullurgy.notemyshow.feature.catalog

import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.storage.InMemoryKeyValueStorage
import com.techullurgy.notemyshow.core.storage.PreferencesStore
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoCatalog
import com.techullurgy.notemyshow.feature.catalog.domain.MovieRepository
import com.techullurgy.notemyshow.feature.catalog.domain.ObserveSelectedCityUseCase
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesAction
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesViewModel
import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MoviesViewModelTest : MainDispatcherTest() {
    private val preferences = PreferencesStore(InMemoryKeyValueStorage())
    private val movies = mock<MovieRepository> {
        everySuspend { nowShowing(any()) } returns AppResult.Success(DemoCatalog.movies)
    }

    @Test
    fun reloadsWhenCityChanges() = runTest(dispatcher) {
        MoviesViewModel(ObserveSelectedCityUseCase(preferences), movies)
        advanceUntilIdle()
        preferences.setCity("mumbai")
        advanceUntilIdle()

        verifySuspend { movies.nowShowing(ObserveSelectedCityUseCase.DEFAULT_CITY_ID) }
        verifySuspend { movies.nowShowing("mumbai") }
    }

    @Test
    fun languageFilterNarrowsVisibleMovies() = runTest(dispatcher) {
        val vm = MoviesViewModel(ObserveSelectedCityUseCase(preferences), movies)
        advanceUntilIdle()
        val language = vm.state.value.options.languages.first()

        vm.onAction(MoviesAction.ToggleLanguage(language))

        assertTrue(vm.state.value.visible.isNotEmpty())
        assertTrue(vm.state.value.visible.all { language in it.languages })
        vm.onAction(MoviesAction.ClearFilters)
        assertEquals(DemoCatalog.movies.size, vm.state.value.visible.size)
    }
}
