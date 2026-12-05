package com.techullurgy.notemyshow.feature.catalog.presentation.common

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.toAsync
import com.techullurgy.notemyshow.feature.catalog.domain.ObserveSelectedCityUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

data class CityListState<T>(val cityId: String = "", val items: Async<List<T>> = Async.Loading)

sealed interface CityListAction {
    data object Retry : CityListAction
}

/**
 * Template for "list of X in the selected city" components (Open/Closed: subclasses only say
 * how to fetch). Re-queries whenever the city changes, and on retry.
 */
abstract class CityScopedListViewModel<T>(
    observeCity: ObserveSelectedCityUseCase,
) : MviViewModel<CityListState<T>, CityListAction, Nothing>(CityListState()) {

    private val retries = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    init {
        viewModelScope.launch {
            combine(observeCity().distinctUntilChanged(), retries.onStart { emit(Unit) }) { city, _ -> city }
                .collect { city ->
                    setState { copy(cityId = city, items = Async.Loading) }
                    val result = fetch(city)
                    setState { copy(items = result.toAsync()) }
                }
        }
    }

    protected abstract suspend fun fetch(cityId: String): AppResult<List<T>>

    override fun onAction(action: CityListAction) {
        when (action) {
            CityListAction.Retry -> retries.tryEmit(Unit)
        }
    }
}
