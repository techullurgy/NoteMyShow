package com.techullurgy.notemyshow.feature.catalog.presentation.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.core.viewmodel.componentViewModel

/** Self-contained component: owns its own ViewModel through the component store. */
@Composable
fun CityChip(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = componentViewModel<CityLabelViewModel>("city-label")
    val label by viewModel.label.collectAsStateWithLifecycle()
    AssistChip(
        onClick = onClick,
        label = { Text(label.ifEmpty { "Select city" }) },
        leadingIcon = { Icon(Icons.Filled.LocationOn, null) },
        trailingIcon = { Icon(Icons.Filled.KeyboardArrowDown, "Change city") },
        modifier = modifier,
    )
}
