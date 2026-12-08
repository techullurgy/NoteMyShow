package com.techullurgy.notemyshow.feature.catalog.presentation.city

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.dataOrNull
import com.techullurgy.notemyshow.core.result.toAsync
import com.techullurgy.notemyshow.feature.catalog.domain.CityRepository
import com.techullurgy.notemyshow.feature.catalog.domain.ObserveSelectedCityUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.SelectCityUseCase
import kotlinx.coroutines.launch

data class CityPickerState(
    val cities: Async<List<CityDto>> = Async.Loading,
    val selectedId: String = "",
    val query: String = "",
) {
    private val matching: List<CityDto>
        get() = cities.dataOrNull.orEmpty().filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }

    val popular: List<CityDto> get() = matching.filter { it.popular }
    val others: List<CityDto> get() = matching.filterNot { it.popular }.sortedBy { it.name }
}

sealed interface CityPickerAction {
    data class Query(val value: String) : CityPickerAction
    data class Select(val city: CityDto) : CityPickerAction
    data object Retry : CityPickerAction
}

sealed interface CityPickerEvent {
    data object Done : CityPickerEvent
}

class CityPickerViewModel(
    private val cities: CityRepository,
    private val observeCity: ObserveSelectedCityUseCase,
    private val selectCity: SelectCityUseCase,
) : MviViewModel<CityPickerState, CityPickerAction, CityPickerEvent>(CityPickerState()) {

    init {
        viewModelScope.launch { observeCity().collect { id -> setState { copy(selectedId = id) } } }
        load()
    }

    override fun onAction(action: CityPickerAction) {
        when (action) {
            is CityPickerAction.Query -> setState { copy(query = action.value) }
            is CityPickerAction.Select -> {
                selectCity(action.city.id)
                sendEvent(CityPickerEvent.Done)
            }
            CityPickerAction.Retry -> load()
        }
    }

    private fun load() {
        setState { copy(cities = Async.Loading) }
        viewModelScope.launch {
            val result = cities.cities().toAsync()
            setState { copy(cities = result) }
        }
    }
}
