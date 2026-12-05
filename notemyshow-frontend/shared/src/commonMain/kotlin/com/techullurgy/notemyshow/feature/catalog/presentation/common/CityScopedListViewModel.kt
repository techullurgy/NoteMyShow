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
 * "List of X in the selected city" components (Open/Closed: subclasses only pass the query).
 * Re-queries whenever the city changes, and on retry.
 *
 * The query is a constructor function rather than an abstract member: `init` may run the first
 * query immediately (Main.immediate), before a subclass's own properties are initialised.
 */
abstract class CityScopedListViewModel<T>(
    observeCity: ObserveSelectedCityUseCase,
    private val fetch: suspend (cityId: String) -> AppResult<List<T>>,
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

    override fun onAction(action: CityListAction) {
        when (action) {
            CityListAction.Retry -> retries.tryEmit(Unit)
        }
    }
}
