package com.techullurgy.notemyshow.feature.catalog.presentation.showpicker

import com.techullurgy.notemyshow.common.dto.TheatreShowsDto
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.catalog.domain.GetBookableDatesUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.ObserveSelectedCityUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.feature.catalog.presentation.common.DatedShowsViewModel
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate

/** "Book tickets" for one movie: theatres in the selected city with that day's showtimes. */
class ShowPickerViewModel(
    private val movieId: String,
    private val observeCity: ObserveSelectedCityUseCase,
    private val shows: ShowRepository,
    getDates: GetBookableDatesUseCase,
) : DatedShowsViewModel<TheatreShowsDto>(getDates) {

    init {
        start()
    }

    override suspend fun fetch(date: LocalDate): AppResult<List<TheatreShowsDto>> =
        shows.showsForMovie(movieId, observeCity().first(), date)
}
