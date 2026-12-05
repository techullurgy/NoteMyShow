package com.techullurgy.notemyshow.core.designsystem.molecules

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.core.designsystem.atoms.PosterArt
import com.techullurgy.notemyshow.core.designsystem.atoms.RatingBadge
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import com.techullurgy.notemyshow.core.format.Formatters

/** Poster card: 2:3 artwork with rating overlay, title and genre line. */
@Composable
fun MovieCard(movie: MovieSummaryDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier, color = MaterialTheme.colorScheme.surface) {
        Column {
            Box {
                PosterArt(
                    imageUrl = movie.posterUrl,
                    title = movie.title,
                    modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f),
                )
                RatingBadge(
                    rating = movie.rating,
                    votes = Formatters.votes(movie.votes),
                    modifier = Modifier.align(Alignment.BottomStart).padding(Spacing.sm),
                )
            }
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = Spacing.sm),
            )
            Text(
                text = movie.genres.joinToString(" / "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
