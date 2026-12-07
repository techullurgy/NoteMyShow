package com.techullurgy.notemyshow.feature.catalog.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.molecules.MovieCard
import com.techullurgy.notemyshow.core.designsystem.molecules.SectionHeader
import com.techullurgy.notemyshow.core.designsystem.molecules.TheatreCard
import com.techullurgy.notemyshow.core.designsystem.organisms.HeroCarousel
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage

/** Top-rated releases from the "now showing" list. */
@Composable
internal fun HeroSection(items: Async<List<MovieSummaryDto>>, onMovieClick: (MovieSummaryDto) -> Unit) {
    when (items) {
        Async.Loading -> Skeleton(Modifier.fillMaxWidth().height(220.dp).padding(horizontal = Spacing.lg))
        is Async.Failure -> Unit
        is Async.Success -> HeroCarousel(
            movies = items.data.sortedByDescending { it.rating }.take(5),
            onMovieClick = onMovieClick,
        )
    }
}

@Composable
internal fun NowShowingRail(
    items: Async<List<MovieSummaryDto>>,
    onRetry: () -> Unit,
    onMovieClick: (MovieSummaryDto) -> Unit,
    onSeeAll: () -> Unit,
) {
    Rail(
        title = "Now showing",
        eyebrow = "In cinemas",
        onSeeAll = onSeeAll,
        items = items,
        onRetry = onRetry,
        key = { it.id },
    ) { movie -> MovieCard(movie, { onMovieClick(movie) }, Modifier.width(150.dp)) }
}

@Composable
internal fun TheatresRail(
    items: Async<List<TheatreSummaryDto>>,
    onRetry: () -> Unit,
    onTheatreClick: (TheatreSummaryDto) -> Unit,
    onSeeAll: () -> Unit,
) {
    Rail(
        title = "Cinemas near you",
        eyebrow = "Theatres",
        onSeeAll = onSeeAll,
        items = items,
        onRetry = onRetry,
        key = { it.id },
    ) { theatre -> TheatreCard(theatre, { onTheatreClick(theatre) }, Modifier.width(280.dp)) }
}

@Composable
private fun <T> Rail(
    title: String,
    eyebrow: String,
    onSeeAll: () -> Unit,
    items: Async<List<T>>,
    onRetry: () -> Unit,
    key: (T) -> String,
    item: @Composable (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        SectionHeader(title, Modifier.padding(horizontal = Spacing.lg), eyebrow = eyebrow, actionLabel = "See all", onAction = onSeeAll)
        when (items) {
            Async.Loading -> Skeleton(Modifier.fillMaxWidth().height(200.dp).padding(horizontal = Spacing.lg))
            is Async.Failure -> ErrorState(items.error.userMessage(), onRetry)
            is Async.Success -> LazyRow(
                contentPadding = PaddingValues(horizontal = Spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                items(items.data, key = key, contentType = { "rail-item" }) { item(it) }
            }
        }
    }
}
