package com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.MovieShowsDto
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.toAsync
import com.techullurgy.notemyshow.feature.catalog.domain.GetBookableDatesUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.feature.catalog.domain.TheatreRepository
import com.techullurgy.notemyshow.feature.catalog.presentation.common.DatedShowsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** Header component: theatre info and screens. */
class TheatreInfoViewModel(
    private val theatreId: String,
    private val theatres: TheatreRepository,
) : ViewModel() {
    val state: StateFlow<Async<TheatreDetailsDto>>
        field = MutableStateFlow<Async<TheatreDetailsDto>>(Async.Loading)

    init {
        retry()
    }

    fun retry() {
        state.value = Async.Loading
        viewModelScope.launch { state.value = theatres.details(theatreId).toAsync() }
    }
}

/** Shows component: movies playing at this theatre on the selected date. */
class TheatreShowsViewModel(
    private val theatreId: String,
    private val shows: ShowRepository,
    getDates: GetBookableDatesUseCase,
) : DatedShowsViewModel<MovieShowsDto>(getDates) {

    init {
        start()
    }

    override suspend fun fetch(date: LocalDate): AppResult<List<MovieShowsDto>> = shows.showsForTheatre(theatreId, date)
}
