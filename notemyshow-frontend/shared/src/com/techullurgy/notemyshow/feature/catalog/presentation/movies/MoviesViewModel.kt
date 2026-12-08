package com.techullurgy.notemyshow.feature.catalog.presentation.movies

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.dataOrNull
import com.techullurgy.notemyshow.core.result.toAsync
import com.techullurgy.notemyshow.feature.catalog.domain.FilterOptions
import com.techullurgy.notemyshow.feature.catalog.domain.MovieFilter
import com.techullurgy.notemyshow.feature.catalog.domain.MovieRepository
import com.techullurgy.notemyshow.feature.catalog.domain.ObserveSelectedCityUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

data class MoviesState(
    val movies: Async<List<MovieSummaryDto>> = Async.Loading,
    val filter: MovieFilter = MovieFilter(),
) {
    val options: FilterOptions get() = FilterOptions.from(movies.dataOrNull.orEmpty())
    val visible: List<MovieSummaryDto> get() = movies.dataOrNull.orEmpty().filter(filter::matches)
}

sealed interface MoviesAction {
    data class Query(val value: String) : MoviesAction
    data class ToggleLanguage(val language: String) : MoviesAction
    data class ToggleGenre(val genre: String) : MoviesAction
    data object ClearFilters : MoviesAction
    data object Retry : MoviesAction
}

class MoviesViewModel(
    observeCity: ObserveSelectedCityUseCase,
    private val movies: MovieRepository,
) : MviViewModel<MoviesState, MoviesAction, Nothing>(MoviesState()) {

    private val retries = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    init {
        viewModelScope.launch {
            combine(observeCity().distinctUntilChanged(), retries.onStart { emit(Unit) }) { city, _ -> city }
                .collect { city ->
                    setState { copy(movies = Async.Loading) }
                    val result = movies.nowShowing(city).toAsync()
                    setState { copy(movies = result) }
                }
        }
    }

    override fun onAction(action: MoviesAction) {
        when (action) {
            is MoviesAction.Query -> setState { copy(filter = filter.copy(query = action.value)) }
            is MoviesAction.ToggleLanguage -> setState { copy(filter = filter.copy(languages = filter.languages.toggle(action.language))) }
            is MoviesAction.ToggleGenre -> setState { copy(filter = filter.copy(genres = filter.genres.toggle(action.genre))) }
            MoviesAction.ClearFilters -> setState { copy(filter = MovieFilter()) }
            MoviesAction.Retry -> retries.tryEmit(Unit)
        }
    }

    private fun Set<String>.toggle(value: String) = if (value in this) this - value else this + value
}
