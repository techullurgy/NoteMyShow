package com.techullurgy.notemyshow.feature.catalog.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.techullurgy.notemyshow.core.designsystem.preview.CaseProvider
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentCase
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewCase
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.Sample
import com.techullurgy.notemyshow.core.designsystem.preview.sample
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityChip
import com.techullurgy.notemyshow.feature.catalog.presentation.home.HeroSection
import com.techullurgy.notemyshow.feature.catalog.presentation.home.NowShowingRail
import com.techullurgy.notemyshow.feature.catalog.presentation.home.TheatresRail
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.AboutTab
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.CastTab
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieHeader
import com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails.TheatreInfo

internal class CityChipCases : CaseProvider<Sample>(
    "City chosen" sample { CityChip(PreviewData.city.name, {}) },
    "No city yet" sample { CityChip("", {}) },
)

@ComponentPreviews
@Composable
private fun CityChipPreview(@PreviewParameter(CityChipCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class HeroSectionCases : CaseProvider<Sample>(
    "Loaded" sample { HeroSection(Async.Success(PreviewData.movies), {}) },
    "Loading" sample { HeroSection(Async.Loading, {}) },
    "Error" sample { HeroSection(Async.Failure(AppError.Network), {}) },
)

@ComponentPreviews
@Composable
private fun HeroSectionPreview(@PreviewParameter(HeroSectionCases::class) case: PreviewCase<Sample>) = ComponentCase(case, padded = false)

internal class NowShowingRailCases : CaseProvider<Sample>(
    "Loaded" sample { Column { NowShowingRail(Async.Success(PreviewData.movies), {}, {}, {}) } },
    "Loading" sample { Column { NowShowingRail(Async.Loading, {}, {}, {}) } },
    "Error" sample { Column { NowShowingRail(Async.Failure(AppError.Network), {}, {}, {}) } },
)

@ComponentPreviews
@Composable
private fun NowShowingRailPreview(@PreviewParameter(NowShowingRailCases::class) case: PreviewCase<Sample>) = ComponentCase(case, padded = false)

internal class TheatresRailCases : CaseProvider<Sample>(
    "Loaded" sample { Column { TheatresRail(Async.Success(PreviewData.theatres), {}, {}, {}) } },
    "Loading" sample { Column { TheatresRail(Async.Loading, {}, {}, {}) } },
    "Error" sample { Column { TheatresRail(Async.Failure(AppError.Network), {}, {}, {}) } },
)

@ComponentPreviews
@Composable
private fun TheatresRailPreview(@PreviewParameter(TheatresRailCases::class) case: PreviewCase<Sample>) = ComponentCase(case, padded = false)

internal class MovieDetailsPartsCases : CaseProvider<Sample>(
    "Header" sample { MovieHeader(PreviewData.movie) },
    "Header, other movie" sample { MovieHeader(PreviewData.movies[1]) },
    "About tab" sample { AboutTab(PreviewData.movieDetails) },
    "Cast tab" sample { CastTab(PreviewData.movieDetails) },
)

@ComponentPreviews
@Composable
private fun MovieDetailsPartsPreview(@PreviewParameter(MovieDetailsPartsCases::class) case: PreviewCase<Sample>) = ComponentCase(case, padded = false)

internal class TheatreInfoCases : CaseProvider<Sample>(
    "Theatre info" sample { TheatreInfo(PreviewData.theatreDetails) },
)

@ComponentPreviews
@Composable
private fun TheatreInfoPreview(@PreviewParameter(TheatreInfoCases::class) case: PreviewCase<Sample>) = ComponentCase(case, padded = false)
