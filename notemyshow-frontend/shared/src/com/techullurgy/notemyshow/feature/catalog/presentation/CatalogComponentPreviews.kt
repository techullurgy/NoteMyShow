package com.techullurgy.notemyshow.feature.catalog.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentPreview
import com.techullurgy.notemyshow.core.designsystem.preview.ComponentPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewTheme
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

@ComponentPreviews
@Composable
private fun CityChipPreview() = ComponentPreview {
    CityChip(PreviewData.city.name, {})
    CityChip("", {}) // no city chosen yet
}

@ComponentPreviews
@Composable
private fun HeroSectionPreview() = PreviewTheme { HeroSection(Async.Success(PreviewData.movies), {}) }

@ComponentPreviews
@Composable
private fun NowShowingRailPreview() = PreviewTheme {
    Column {
        NowShowingRail(Async.Success(PreviewData.movies), {}, {}, {})
        NowShowingRail(Async.Failure(AppError.Network), {}, {}, {})
    }
}

@ComponentPreviews
@Composable
private fun TheatresRailPreview() = PreviewTheme {
    Column {
        TheatresRail(Async.Success(PreviewData.theatres), {}, {}, {})
        TheatresRail(Async.Loading, {}, {}, {})
    }
}

@ComponentPreviews
@Composable
private fun MovieHeaderPreview() = PreviewTheme { MovieHeader(PreviewData.movie) }

@ComponentPreviews
@Composable
private fun AboutTabPreview() = PreviewTheme { AboutTab(PreviewData.movieDetails) }

@ComponentPreviews
@Composable
private fun CastTabPreview() = PreviewTheme { CastTab(PreviewData.movieDetails) }

@ComponentPreviews
@Composable
private fun TheatreInfoPreview() = PreviewTheme { TheatreInfo(PreviewData.theatreDetails) }
