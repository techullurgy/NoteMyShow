package com.techullurgy.notemyshow.feature.catalog.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.designsystem.preview.CaseProvider
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewCase
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenCase
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.named
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.catalog.domain.MovieFilter
import com.techullurgy.notemyshow.feature.catalog.presentation.city.CityPickerContent
import com.techullurgy.notemyshow.feature.catalog.presentation.city.CityPickerState
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityListState
import com.techullurgy.notemyshow.feature.catalog.presentation.home.HomeContent
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesContent
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesState
import com.techullurgy.notemyshow.feature.catalog.presentation.theatres.TheatresContent

private val city = PreviewData.city.name

// --- Home ---

/** The two rails of the home screen, each loading, loaded or failed on its own. */
internal class HomeRails(val movies: Async<List<MovieSummaryDto>>, val theatres: Async<List<TheatreSummaryDto>>)

internal class HomeCases : CaseProvider<HomeRails>(
    "Loaded" named HomeRails(Async.Success(PreviewData.movies), Async.Success(PreviewData.theatres)),
    "Loading" named HomeRails(Async.Loading, Async.Loading),
    "Movies loaded, theatres loading" named HomeRails(Async.Success(PreviewData.movies), Async.Loading),
    "Movies failed, theatres loaded" named HomeRails(Async.Failure(AppError.Network), Async.Success(PreviewData.theatres)),
    "Error" named HomeRails(Async.Failure(AppError.Network), Async.Failure(AppError.Network)),
)

@ScreenPreviews
@Composable
private fun HomePreview(@PreviewParameter(HomeCases::class) case: PreviewCase<HomeRails>) =
    ScreenCase(case) { HomeContent(case.value.movies, case.value.theatres, city, {}, {}, {}, {}, {}, {}, {}) }

// --- Movies ---

private val moviesLoaded = MoviesState(Async.Success(PreviewData.movies))

internal class MoviesCases : CaseProvider<MoviesState>(
    "Loaded" named moviesLoaded,
    "Filtered by language" named moviesLoaded.copy(filter = MovieFilter(languages = setOf(PreviewData.movie.languages.first()))),
    "Filtered by genre" named moviesLoaded.copy(filter = MovieFilter(genres = setOf(PreviewData.movie.genres.first()))),
    "Searching" named moviesLoaded.copy(filter = MovieFilter(query = PreviewData.movie.title.take(3))),
    "No matches" named moviesLoaded.copy(filter = MovieFilter(query = "zzz")),
    "Loading" named MoviesState(),
    "Error" named MoviesState(Async.Failure(AppError.Network)),
)

@ScreenPreviews
@Composable
private fun MoviesPreview(@PreviewParameter(MoviesCases::class) case: PreviewCase<MoviesState>) =
    ScreenCase(case) { MoviesContent(case.value, {}, {}, {}, city) }

// --- Theatres ---

internal class TheatresCases : CaseProvider<Pair<CityListState<TheatreSummaryDto>, String?>>(
    "Loaded" named (CityListState(PreviewData.city.id, Async.Success(PreviewData.theatres)) to null),
    "One selected" named (CityListState(PreviewData.city.id, Async.Success(PreviewData.theatres)) to PreviewData.theatres[1].id),
    "Empty" named (CityListState(PreviewData.city.id, Async.Success(emptyList<TheatreSummaryDto>())) to null),
    "Loading" named (CityListState<TheatreSummaryDto>() to null),
    "Error" named (CityListState<TheatreSummaryDto>(items = Async.Failure(AppError.Network)) to null),
)

@ScreenPreviews
@Composable
private fun TheatresPreview(@PreviewParameter(TheatresCases::class) case: PreviewCase<Pair<CityListState<TheatreSummaryDto>, String?>>) =
    ScreenCase(case) { TheatresContent(case.value.first, {}, case.value.second, {}, {}, city) }

// --- City picker ---

private val cityPicker = CityPickerState(Async.Success(PreviewData.cities))

internal class CityPickerCases : CaseProvider<CityPickerState>(
    "Nothing selected" named cityPicker,
    "City selected" named cityPicker.copy(selectedId = PreviewData.city.id),
    "Searching" named cityPicker.copy(query = PreviewData.cities.last().name.take(3)),
    "No results" named cityPicker.copy(query = "zzz"),
    "Loading" named CityPickerState(),
    "Error" named CityPickerState(Async.Failure(AppError.Network)),
)

@ScreenPreviews
@Composable
private fun CityPickerPreview(@PreviewParameter(CityPickerCases::class) case: PreviewCase<CityPickerState>) =
    ScreenCase(case) { CityPickerContent(case.value, {}, {}) }
