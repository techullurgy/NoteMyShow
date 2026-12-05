package com.techullurgy.notemyshow.feature.catalog

import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.storage.InMemoryKeyValueStorage
import com.techullurgy.notemyshow.core.storage.PreferencesStore
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoCatalog
import com.techullurgy.notemyshow.feature.catalog.domain.MovieRepository
import com.techullurgy.notemyshow.feature.catalog.domain.ObserveSelectedCityUseCase
import com.techullurgy.notemyshow.feature.catalog.presentation.common.NowShowingViewModel
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class CityScopedListViewModelTest {

    @AfterTest
    fun reset() = Dispatchers.resetMain()

    /** Regression: with an immediate Main, the first query runs inside the base-class init. */
    @Test
    fun loadsWhenMainDispatchesImmediately() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val movies = mock<MovieRepository> { everySuspend { nowShowing(any()) } returns AppResult.Success(DemoCatalog.movies) }

        val vm = NowShowingViewModel(ObserveSelectedCityUseCase(PreferencesStore(InMemoryKeyValueStorage())), movies)

        assertIs<Async.Success<*>>(vm.state.value.items)
    }
}
