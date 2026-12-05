package com.techullurgy.notemyshow.feature.catalog.presentation.common

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.toAsync
import com.techullurgy.notemyshow.feature.catalog.domain.GetBookableDatesUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

data class DatedShowsState<T>(
    val dates: List<LocalDate>,
    val selectedDate: LocalDate,
    val items: Async<List<T>> = Async.Loading,
)

sealed interface DatedShowsAction {
    data class SelectDate(val date: LocalDate) : DatedShowsAction
    data object Retry : DatedShowsAction
}

/** Date strip + shows for that date; subclasses only provide the query (Template Method). */
abstract class DatedShowsViewModel<T>(getDates: GetBookableDatesUseCase) :
    MviViewModel<DatedShowsState<T>, DatedShowsAction, Nothing>(
        getDates().let { DatedShowsState(dates = it, selectedDate = it.first()) },
    ) {

    private var loading: Job? = null

    /** Subclasses call this at the end of their init, once their own fields are set. */
    protected fun start() = load()

    protected abstract suspend fun fetch(date: LocalDate): AppResult<List<T>>

    override fun onAction(action: DatedShowsAction) {
        when (action) {
            is DatedShowsAction.SelectDate -> if (action.date != currentState.selectedDate) {
                setState { copy(selectedDate = action.date) }
                load()
            }
            DatedShowsAction.Retry -> load()
        }
    }

    private fun load() {
        loading?.cancel()
        setState { copy(items = Async.Loading) }
        loading = viewModelScope.launch {
            val result = fetch(currentState.selectedDate).toAsync()
            setState { copy(items = result) }
        }
    }
}
