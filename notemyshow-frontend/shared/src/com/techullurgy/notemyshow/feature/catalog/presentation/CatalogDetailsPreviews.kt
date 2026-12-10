package com.techullurgy.notemyshow.feature.catalog.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.techullurgy.notemyshow.common.dto.MovieShowsDto
import com.techullurgy.notemyshow.common.dto.TheatreDetailsDto
import com.techullurgy.notemyshow.common.dto.TheatreShowsDto
import com.techullurgy.notemyshow.core.designsystem.preview.CaseProvider
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewCase
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenCase
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.named
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.catalog.presentation.common.DatedShowsState
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieDetailsContent
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieDetailsState
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieTab
import com.techullurgy.notemyshow.feature.catalog.presentation.showpicker.ShowPickerContent
import com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails.TheatreDetailsContent

// --- Movie details ---

private val movieLoaded = MovieDetailsState(Async.Success(PreviewData.movieDetails))

internal class MovieDetailsCases : CaseProvider<MovieDetailsState>(
    "About tab" named movieLoaded,
    "Cast tab" named movieLoaded.copy(tab = MovieTab.Cast),
    "Loading" named MovieDetailsState(),
    "Not found" named MovieDetailsState(Async.Failure(AppError.NotFound)),
    "Network error" named MovieDetailsState(Async.Failure(AppError.Network)),
)

@ScreenPreviews
@Composable
private fun MovieDetailsPreview(@PreviewParameter(MovieDetailsCases::class) case: PreviewCase<MovieDetailsState>) =
    ScreenCase(case) { MovieDetailsContent(case.value, {}, {}, {}) }

// --- Show picker (the shows of one movie, by theatre) ---

private fun theatreShows(items: Async<List<TheatreShowsDto>>) = DatedShowsState(PreviewData.dates, PreviewData.today, items)

internal class ShowPickerCases : CaseProvider<DatedShowsState<TheatreShowsDto>>(
    "Shows" named theatreShows(Async.Success(PreviewData.theatreShows)),
    "Later day selected" named theatreShows(Async.Success(PreviewData.theatreShows)).copy(selectedDate = PreviewData.dates[3]),
    "No shows" named theatreShows(Async.Success(emptyList())),
    "Loading" named theatreShows(Async.Loading),
    "Error" named theatreShows(Async.Failure(AppError.Network)),
)

@ScreenPreviews
@Composable
private fun ShowPickerPreview(@PreviewParameter(ShowPickerCases::class) case: PreviewCase<DatedShowsState<TheatreShowsDto>>) =
    ScreenCase(case) { ShowPickerContent(PreviewData.movie.title, case.value, {}, {}, { _, _ -> }) }

// --- Theatre details (the shows of one theatre, by movie) ---

private fun movieShows(items: Async<List<MovieShowsDto>>) = DatedShowsState(PreviewData.dates, PreviewData.today, items)

/** The theatre itself and its shows load separately. */
internal class TheatreScreen(val theatre: Async<TheatreDetailsDto>, val shows: DatedShowsState<MovieShowsDto>)

internal class TheatreDetailsCases : CaseProvider<TheatreScreen>(
    "Shows" named TheatreScreen(Async.Success(PreviewData.theatreDetails), movieShows(Async.Success(PreviewData.movieShows))),
    "No shows" named TheatreScreen(Async.Success(PreviewData.theatreDetails), movieShows(Async.Success(emptyList()))),
    "Shows loading" named TheatreScreen(Async.Success(PreviewData.theatreDetails), movieShows(Async.Loading)),
    "Shows failed" named TheatreScreen(Async.Success(PreviewData.theatreDetails), movieShows(Async.Failure(AppError.Network))),
    "Theatre loading" named TheatreScreen(Async.Loading, movieShows(Async.Loading)),
    "Theatre failed" named TheatreScreen(Async.Failure(AppError.Network), movieShows(Async.Loading)),
)

@ScreenPreviews
@Composable
private fun TheatreDetailsPreview(@PreviewParameter(TheatreDetailsCases::class) case: PreviewCase<TheatreScreen>) =
    ScreenCase(case) { TheatreDetailsContent(case.value.theatre, case.value.shows, {}, {}, {}, { _, _, _ -> }) }
