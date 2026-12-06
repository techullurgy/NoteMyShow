package com.techullurgy.notemyshow.feature.catalog.presentation

import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.catalog.domain.CityRepository
import com.techullurgy.notemyshow.feature.catalog.domain.ObserveSelectedCityUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.SelectCityUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.TheatreRepository
import com.techullurgy.notemyshow.feature.catalog.presentation.city.CityPickerAction
import com.techullurgy.notemyshow.feature.catalog.presentation.city.CityPickerEvent
import com.techullurgy.notemyshow.feature.catalog.presentation.city.CityPickerViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityLabelViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityListAction
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityTheatresViewModel
import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import com.techullurgy.notemyshow.testutil.TestData
import com.techullurgy.notemyshow.testutil.preferences
import com.techullurgy.notemyshow.testutil.record
import dev.mokkery.answering.returns
import dev.mokkery.answering.sequentially
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CityPickerViewModelTest : MainDispatcherTest() {
    private val cities = mock<CityRepository> { everySuspend { cities() } returns AppResult.Success(TestData.cities) }
    private val prefs = preferences()
    private fun vm() = CityPickerViewModel(cities, ObserveSelectedCityUseCase(prefs), SelectCityUseCase(prefs))

    @Test
    fun splitsPopularAndOtherCitiesAndMarksTheSelection() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        assertEquals(listOf("Chennai", "Bengaluru", "Mumbai", "Delhi NCR", "Hyderabad"), vm.state.value.popular.map { it.name })
        assertEquals(listOf("Kochi"), vm.state.value.others.map { it.name })
        assertEquals("chennai", vm.state.value.selectedId)
    }

    @Test
    fun otherCitiesAreAlphabetical() = runTest(dispatcher) {
        val extra = listOf(CityDto("z", "Zirakpur", "PB", 0.0, 0.0), CityDto("a", "Agra", "UP", 0.0, 0.0))
        everySuspend { cities.cities() } returns AppResult.Success(TestData.cities + extra)
        val vm = vm()
        advanceUntilIdle()
        assertEquals(listOf("Agra", "Kochi", "Zirakpur"), vm.state.value.others.map { it.name })
    }

    @Test
    fun searchIsTrimmedAndCaseInsensitive() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(CityPickerAction.Query("  KO "))
        assertEquals(emptyList(), vm.state.value.popular)
        assertEquals(listOf("Kochi"), vm.state.value.others.map { it.name })

        vm.onAction(CityPickerAction.Query("zzz"))
        assertEquals(emptyList(), vm.state.value.popular + vm.state.value.others)
    }

    @Test
    fun selectingPersistsTheCityAndCloses() = runTest(dispatcher) {
        val vm = vm()
        val events = record(vm.events)
        advanceUntilIdle()
        vm.onAction(CityPickerAction.Select(TestData.cities.last()))
        advanceUntilIdle()

        assertEquals("kochi", prefs.cityId.value)
        assertEquals("kochi", vm.state.value.selectedId)
        assertEquals(listOf<CityPickerEvent>(CityPickerEvent.Done), events)
    }

    @Test
    fun failureShowsNoCitiesUntilRetried() = runTest(dispatcher) {
        everySuspend { cities.cities() } sequentially {
            returns(AppResult.Failure(AppError.Network))
            returns(AppResult.Success(TestData.cities))
        }
        val vm = vm()
        advanceUntilIdle()
        assertEquals(Async.Failure(AppError.Network), vm.state.value.cities)
        assertEquals(emptyList(), vm.state.value.popular)

        vm.onAction(CityPickerAction.Retry)
        advanceUntilIdle()
        assertEquals(6, vm.state.value.popular.size + vm.state.value.others.size)
    }
}

class CityScopedViewModelsTest : MainDispatcherTest() {
    private val theatres = mock<TheatreRepository> {
        everySuspend { theatres(any()) } returns AppResult.Success(emptyList())
    }

    @Test
    fun theatresReloadForEveryNewCityButNotForTheSameOne() = runTest(dispatcher) {
        everySuspend { theatres.theatres("chennai") } returns AppResult.Success(TestData.theatres.filter { it.cityId == "chennai" })
        everySuspend { theatres.theatres("kochi") } returns AppResult.Success(TestData.theatres.filter { it.cityId == "kochi" })
        val prefs = preferences()
        val vm = CityTheatresViewModel(ObserveSelectedCityUseCase(prefs), theatres)
        advanceUntilIdle()
        assertEquals("chennai", vm.state.value.cityId)

        prefs.setCity("kochi")
        advanceUntilIdle()
        assertEquals("kochi", vm.state.value.cityId)
        val items = (vm.state.value.items as Async.Success).data
        assertEquals(setOf("kochi"), items.map { it.cityId }.toSet())
    }

    @Test
    fun retryReloadsTheCurrentCity() = runTest(dispatcher) {
        everySuspend { theatres.theatres("chennai") } sequentially {
            returns(AppResult.Failure(AppError.Network))
            returns(AppResult.Success(emptyList()))
        }
        val vm = CityTheatresViewModel(ObserveSelectedCityUseCase(preferences()), theatres)
        advanceUntilIdle()
        assertEquals(Async.Failure(AppError.Network), vm.state.value.items)

        vm.onAction(CityListAction.Retry)
        advanceUntilIdle()
        assertEquals(Async.Success(emptyList()), vm.state.value.items)
    }
}

class CityLabelViewModelTest : MainDispatcherTest() {
    @Test
    fun showsTheCityName() = runTest(dispatcher) {
        val cities = mock<CityRepository> { everySuspend { cities() } returns AppResult.Success(TestData.cities) }
        val vm = CityLabelViewModel(ObserveSelectedCityUseCase(preferences("delhi")), cities)
        backgroundScope.launch { vm.label.collect {} }
        advanceUntilIdle()
        assertEquals("Delhi NCR", vm.label.value)
    }

    @Test
    fun fallsBackToTheCapitalisedIdWhenTheNameIsUnknown() = runTest(dispatcher) {
        val cities = mock<CityRepository> { everySuspend { cities() } returns AppResult.Failure(AppError.Network) }
        val vm = CityLabelViewModel(ObserveSelectedCityUseCase(preferences("pune")), cities)
        backgroundScope.launch { vm.label.collect {} }
        advanceUntilIdle()
        assertEquals("Pune", vm.label.value)
    }
}
