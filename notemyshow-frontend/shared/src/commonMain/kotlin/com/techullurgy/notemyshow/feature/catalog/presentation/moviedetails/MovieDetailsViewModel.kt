package com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.toAsync
import com.techullurgy.notemyshow.feature.catalog.domain.MovieRepository
import kotlinx.coroutines.launch

enum class MovieTab(val title: String) { About("About"), Cast("Cast & crew") }

data class MovieDetailsState(
    val movie: Async<MovieDetailsDto> = Async.Loading,
    val tab: MovieTab = MovieTab.About,
)

sealed interface MovieDetailsAction {
    data class SelectTab(val tab: MovieTab) : MovieDetailsAction
    data object Retry : MovieDetailsAction
}

class MovieDetailsViewModel(
    private val movieId: String,
    private val movies: MovieRepository,
) : MviViewModel<MovieDetailsState, MovieDetailsAction, Nothing>(MovieDetailsState()) {

    init {
        load()
    }

    override fun onAction(action: MovieDetailsAction) {
        when (action) {
            is MovieDetailsAction.SelectTab -> setState { copy(tab = action.tab) }
            MovieDetailsAction.Retry -> load()
        }
    }

    private fun load() {
        setState { copy(movie = Async.Loading) }
        viewModelScope.launch {
            val result = movies.details(movieId).toAsync()
            setState { copy(movie = result) }
        }
    }
}
