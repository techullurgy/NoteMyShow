package com.techullurgy.notemyshow.core.designsystem.molecules

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.core.format.Formatters
import kotlinx.datetime.LocalDate

@Composable
fun DateChip(date: LocalDate, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(if (selected) colors.primary else colors.surfaceContainerLow, label = "date")
    val content by animateColorAsState(if (selected) colors.onPrimary else colors.onSurface, label = "dateText")
    Surface(onClick = onClick, modifier = modifier.width(60.dp), shape = MaterialTheme.shapes.medium, color = container, contentColor = content) {
        Column(Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(Formatters.weekday(date).uppercase(), style = MaterialTheme.typography.labelSmall)
            Text(date.day.toString(), style = MaterialTheme.typography.titleLarge)
            Text(Formatters.monthShort(date).uppercase(), style = MaterialTheme.typography.labelSmall)
        }
    }
}
