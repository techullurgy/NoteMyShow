package com.techullurgy.notemyshow.feature.booking.presentation.seats

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsIcons
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing

/** "How many seats?" — asked first, like cinema apps do, so taps can fill adjacent seats. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QuantityPickerSheet(
    initial: Int,
    max: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var quantity by rememberSaveable { mutableIntStateOf(initial) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        QuantityPicker(quantity, max, { quantity = it }, onConfirm)
    }
}

/** Sheet body: seat icons for the current count, one bubble per allowed count, and the confirm button. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QuantityPicker(quantity: Int, max: Int, onQuantityChange: (Int) -> Unit, onConfirm: (Int) -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = Spacing.xl).padding(bottom = Spacing.xl).navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Text("How many seats?", style = MaterialTheme.typography.titleLarge)
        AnimatedContent(
            targetState = quantity,
            transitionSpec = { (scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith fadeOut() },
            label = "seatsIcon",
        ) { count ->
            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                repeat(count) {
                    Icon(NmsIcons.Seat, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                }
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            for (n in 1..max) {
                val selected = n == quantity
                Surface(
                    onClick = { onQuantityChange(n) },
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(44.dp),
                ) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        Text("$n", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        NmsButton("Select $quantity ${if (quantity == 1) "seat" else "seats"}", { onConfirm(quantity) }, Modifier.fillMaxWidth())
    }
}
