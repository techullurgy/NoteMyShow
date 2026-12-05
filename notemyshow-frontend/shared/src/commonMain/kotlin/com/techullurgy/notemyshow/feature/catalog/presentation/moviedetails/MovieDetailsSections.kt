package com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.dto.CastMemberDto
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.core.designsystem.atoms.CertificateBadge
import com.techullurgy.notemyshow.core.designsystem.atoms.PosterArt
import com.techullurgy.notemyshow.core.designsystem.atoms.RatingBadge
import com.techullurgy.notemyshow.core.designsystem.atoms.Tag
import com.techullurgy.notemyshow.core.designsystem.theme.NmsTheme
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.format.Formatters

@Composable
internal fun MovieHeader(movie: MovieSummaryDto) {
    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
        PosterArt(movie.backdropUrl, movie.title, Modifier.fillMaxWidth().aspectRatio(16f / 9f), shape = RectangleShape, showTitle = false)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, NmsTheme.extended.heroScrim))))
        Row(
            Modifier.align(Alignment.BottomStart).padding(Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
            verticalAlignment = Alignment.Bottom,
        ) {
            PosterArt(movie.posterUrl, movie.title, Modifier.width(96.dp).aspectRatio(2f / 3f), showTitle = false)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(movie.title, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    RatingBadge(movie.rating, votes = Formatters.votes(movie.votes))
                    CertificateBadge(movie.certificate)
                }
                Text(
                    "${Formatters.duration(movie.durationMinutes)} · ${movie.genres.joinToString()} · ${Formatters.dayMonth(movie.releaseDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
internal fun AboutTab(movie: MovieDetailsDto) {
    Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            (movie.summary.formats + movie.summary.languages).forEach { Tag(it) }
        }
        Text(movie.synopsis, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
internal fun CastTab(movie: MovieDetailsDto) {
    Column(Modifier.padding(vertical = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        PeopleRow("Cast", movie.cast)
        PeopleRow("Crew", movie.crew)
    }
}

@Composable
private fun PeopleRow(title: String, people: List<CastMemberDto>) {
    if (people.isEmpty()) return
    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = Spacing.lg))
    LazyRow(
        state = rememberLazyListState(),
        contentPadding = PaddingValues(horizontal = Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        items(people, key = { it.name + it.role }, contentType = { "person" }) { person ->
            Column(Modifier.width(84.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                PosterArt(person.imageUrl, person.name, Modifier.size(72.dp), shape = CircleShape, showTitle = false)
                Text(person.name, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(person.role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}
