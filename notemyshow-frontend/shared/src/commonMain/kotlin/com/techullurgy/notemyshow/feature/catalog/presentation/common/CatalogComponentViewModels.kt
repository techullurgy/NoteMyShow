package com.techullurgy.notemyshow.feature.catalog.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.result.getOrNull
import com.techullurgy.notemyshow.feature.catalog.domain.CityRepository
import com.techullurgy.notemyshow.feature.catalog.domain.MovieRepository
import com.techullurgy.notemyshow.feature.catalog.domain.ObserveSelectedCityUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.TheatreRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Movies playing in the selected city (home rails, movies grid). */
class NowShowingViewModel(
    observeCity: ObserveSelectedCityUseCase,
    private val movies: MovieRepository,
) : CityScopedListViewModel<MovieSummaryDto>(observeCity) {
    override suspend fun fetch(cityId: String) = movies.nowShowing(cityId)
}

/** Theatres in the selected city (home rail, theatres list). */
class CityTheatresViewModel(
    observeCity: ObserveSelectedCityUseCase,
    private val theatres: TheatreRepository,
) : CityScopedListViewModel<TheatreSummaryDto>(observeCity) {
    override suspend fun fetch(cityId: String) = theatres.theatres(cityId)
}

/** Display name of the selected city for the location chip. */
class CityLabelViewModel(
    observeCity: ObserveSelectedCityUseCase,
    private val cities: CityRepository,
) : ViewModel() {
    val label: StateFlow<String> = observeCity()
        .map { id -> cities.cities().getOrNull()?.firstOrNull { it.id == id }?.name ?: id.replaceFirstChar { it.uppercase() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")
}
