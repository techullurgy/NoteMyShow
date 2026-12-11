package com.techullurgy.notemyshow.core.designsystem.organisms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.techullurgy.notemyshow.core.designsystem.theme.eyebrow
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.core.designsystem.atoms.CertificateBadge
import com.techullurgy.notemyshow.core.designsystem.atoms.PosterArt
import com.techullurgy.notemyshow.core.designsystem.atoms.RatingBadge
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

/** Auto-advancing featured carousel; neighbouring pages scale and fade (read in draw phase). */
@Composable
fun HeroCarousel(
    movies: List<MovieSummaryDto>,
    onMovieClick: (MovieSummaryDto) -> Unit,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 220.dp,
) {
    if (movies.isEmpty()) return
    val pagerState = rememberPagerState { movies.size }
    AutoAdvance(pagerState)
    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = Spacing.xl),
        pageSpacing = Spacing.md,
        modifier = modifier.fillMaxWidth().height(height),
        key = { movies[it].id },
    ) { page ->
        val movie = movies[page]
        Surface(
            onClick = { onMovieClick(movie) },
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                val offset = (pagerState.currentPage - page + pagerState.currentPageOffsetFraction).absoluteValue
                val fraction = 1f - offset.coerceIn(0f, 1f)
                scaleY = lerp(0.88f, 1f, fraction)
                alpha = lerp(0.6f, 1f, fraction)
            },
        ) {
            Box {
                PosterArt(movie.backdropUrl, movie.title, Modifier.fillMaxSize(), showTitle = false)
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(0.3f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.85f))
                    )
                )
                Column(Modifier.align(Alignment.BottomStart).padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("FEATURED", style = MaterialTheme.typography.eyebrow, color = MaterialTheme.colorScheme.primary)
                    Text(movie.title, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                        RatingBadge(movie.rating)
                        CertificateBadge(movie.certificate)
                        Text(movie.languages.joinToString(", "), style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoAdvance(state: PagerState) {
    LaunchedEffect(state) {
        while (true) {
            delay(4_500)
            if (!state.isScrollInProgress && state.pageCount > 1) {
                state.animateScrollToPage((state.currentPage + 1) % state.pageCount)
            }
        }
    }
}
