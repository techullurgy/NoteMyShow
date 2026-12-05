package com.techullurgy.notemyshow.core.designsystem.organisms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.techullurgy.notemyshow.core.designsystem.molecules.DateChip
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import kotlinx.datetime.LocalDate

@Composable
fun DateStrip(
    dates: List<LocalDate>,
    selected: LocalDate,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        state = rememberLazyListState(),
        contentPadding = PaddingValues(horizontal = Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        items(dates, key = { it.toString() }, contentType = { "date" }) { date ->
            DateChip(date = date, selected = date == selected, onClick = { onSelect(date) })
        }
    }
}
