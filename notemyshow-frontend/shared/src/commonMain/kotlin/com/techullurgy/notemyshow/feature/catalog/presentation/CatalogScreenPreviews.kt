package com.techullurgy.notemyshow.feature.catalog.presentation

import androidx.compose.runtime.Composable
import com.techullurgy.notemyshow.common.dto.MovieShowsDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreShowsDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewTheme
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenPreviews
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.catalog.domain.MovieFilter
import com.techullurgy.notemyshow.feature.catalog.presentation.city.CityPickerContent
import com.techullurgy.notemyshow.feature.catalog.presentation.city.CityPickerState
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityListState
import com.techullurgy.notemyshow.feature.catalog.presentation.common.DatedShowsState
import com.techullurgy.notemyshow.feature.catalog.presentation.home.HomeContent
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieDetailsContent
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieDetailsState
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieTab
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesContent
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesState
import com.techullurgy.notemyshow.feature.catalog.presentation.showpicker.ShowPickerContent
import com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails.TheatreDetailsContent
import com.techullurgy.notemyshow.feature.catalog.presentation.theatres.TheatresContent

private val city = PreviewData.city.name

// --- Home ---

@Composable
private fun Home(movies: Async<List<MovieSummaryDto>>, theatres: Async<List<TheatreSummaryDto>>) =
    PreviewTheme { HomeContent(movies, theatres, city, {}, {}, {}, {}, {}, {}, {}) }

@ScreenPreviews
@Composable
private fun HomePreview() = Home(Async.Success(PreviewData.movies), Async.Success(PreviewData.theatres))

@ScreenPreviews
@Composable
private fun HomeLoadingPreview() = Home(Async.Loading, Async.Loading)

@ScreenPreviews
@Composable
private fun HomeErrorPreview() = Home(Async.Failure(AppError.Network), Async.Failure(AppError.Network))

// --- Movies ---

private val moviesLoaded = MoviesState(Async.Success(PreviewData.movies))

@ScreenPreviews
@Composable
private fun MoviesPreview() = PreviewTheme { MoviesContent(moviesLoaded, {}, {}, {}, city) }

@ScreenPreviews
@Composable
private fun MoviesFilteredPreview() = PreviewTheme {
    val language = PreviewData.movie.languages.first()
    MoviesContent(moviesLoaded.copy(filter = MovieFilter(languages = setOf(language))), {}, {}, {}, city)
}

@ScreenPreviews
@Composable
private fun MoviesNoMatchesPreview() = PreviewTheme {
    MoviesContent(moviesLoaded.copy(filter = MovieFilter(query = "zzz")), {}, {}, {}, city)
}

@ScreenPreviews
@Composable
private fun MoviesLoadingPreview() = PreviewTheme { MoviesContent(MoviesState(), {}, {}, {}, "") }

@ScreenPreviews
@Composable
private fun MoviesErrorPreview() = PreviewTheme { MoviesContent(MoviesState(Async.Failure(AppError.Network)), {}, {}, {}, city) }

// --- Theatres ---

@ScreenPreviews
@Composable
private fun TheatresPreview() = PreviewTheme {
    TheatresContent(CityListState(PreviewData.city.id, Async.Success(PreviewData.theatres)), {}, PreviewData.theatres[1].id, {}, {}, city)
}

@ScreenPreviews
@Composable
private fun TheatresLoadingPreview() = PreviewTheme { TheatresContent(CityListState(), {}, null, {}, {}, city) }

@ScreenPreviews
@Composable
private fun TheatresErrorPreview() = PreviewTheme {
    TheatresContent(CityListState(items = Async.Failure(AppError.Network)), {}, null, {}, {}, city)
}

// --- City picker ---

@ScreenPreviews
@Composable
private fun CityPickerPreview() = PreviewTheme {
    CityPickerContent(CityPickerState(Async.Success(PreviewData.cities), selectedId = PreviewData.city.id), {}, {})
}

@ScreenPreviews
@Composable
private fun CityPickerSearchPreview() = PreviewTheme {
    CityPickerContent(CityPickerState(Async.Success(PreviewData.cities), query = PreviewData.cities.last().name.take(3)), {}, {})
}

@ScreenPreviews
@Composable
private fun CityPickerLoadingPreview() = PreviewTheme { CityPickerContent(CityPickerState(), {}, {}) }

// --- Movie details ---

@ScreenPreviews
@Composable
private fun MovieDetailsAboutPreview() = PreviewTheme {
    MovieDetailsContent(MovieDetailsState(Async.Success(PreviewData.movieDetails)), {}, {}, {})
}

@ScreenPreviews
@Composable
private fun MovieDetailsCastPreview() = PreviewTheme {
    MovieDetailsContent(MovieDetailsState(Async.Success(PreviewData.movieDetails), MovieTab.Cast), {}, {}, {})
}

@ScreenPreviews
@Composable
private fun MovieDetailsLoadingPreview() = PreviewTheme { MovieDetailsContent(MovieDetailsState(), {}, {}, {}) }

@ScreenPreviews
@Composable
private fun MovieDetailsErrorPreview() = PreviewTheme {
    MovieDetailsContent(MovieDetailsState(Async.Failure(AppError.NotFound)), {}, {}, {})
}

// --- Show picker ---

private fun showsState(items: Async<List<TheatreShowsDto>>) = DatedShowsState(PreviewData.dates, PreviewData.today, items)

@ScreenPreviews
@Composable
private fun ShowPickerPreview() = PreviewTheme {
    ShowPickerContent(PreviewData.movie.title, showsState(Async.Success(PreviewData.theatreShows)), {}, {}, { _, _ -> })
}

@ScreenPreviews
@Composable
private fun ShowPickerEmptyPreview() = PreviewTheme {
    ShowPickerContent(PreviewData.movie.title, showsState(Async.Success(emptyList())), {}, {}, { _, _ -> })
}

@ScreenPreviews
@Composable
private fun ShowPickerLoadingPreview() = PreviewTheme {
    ShowPickerContent(PreviewData.movie.title, showsState(Async.Loading), {}, {}, { _, _ -> })
}

// --- Theatre details ---

private fun theatreShows(items: Async<List<MovieShowsDto>>) = DatedShowsState(PreviewData.dates, PreviewData.today, items)

@ScreenPreviews
@Composable
private fun TheatreDetailsPreview() = PreviewTheme {
    TheatreDetailsContent(Async.Success(PreviewData.theatreDetails), theatreShows(Async.Success(PreviewData.movieShows)), {}, {}, {}, { _, _, _ -> })
}

@ScreenPreviews
@Composable
private fun TheatreDetailsNoShowsPreview() = PreviewTheme {
    TheatreDetailsContent(Async.Success(PreviewData.theatreDetails), theatreShows(Async.Success(emptyList())), {}, {}, null, { _, _, _ -> })
}

@ScreenPreviews
@Composable
private fun TheatreDetailsErrorPreview() = PreviewTheme {
    TheatreDetailsContent(Async.Failure(AppError.Network), theatreShows(Async.Loading), {}, {}, {}, { _, _, _ -> })
}
