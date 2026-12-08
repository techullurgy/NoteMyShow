package com.techullurgy.notemyshow.core.designsystem.molecules

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/** Segmented one-time-code input backed by a single text field (paste & autofill friendly). */
@Composable
fun OtpInput(
    code: String,
    length: Int,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    BasicTextField(
        value = code,
        onValueChange = { value -> onCodeChange(value.filter(Char::isDigit).take(length)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = modifier,
        decorationBox = {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(length) { index ->
                    OtpCell(char = code.getOrNull(index), focused = index == code.length, isError = isError)
                }
            }
        },
    )
}

@Composable
private fun OtpCell(char: Char?, focused: Boolean, isError: Boolean) {
    val colors = MaterialTheme.colorScheme
    val border by animateColorAsState(
        when {
            isError -> colors.error
            focused || char != null -> colors.primary
            else -> colors.outlineVariant
        },
        label = "otp",
    )
    Box(
        Modifier.size(48.dp, 56.dp).border(if (focused) 2.dp else 1.dp, border, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center,
    ) {
        Text(char?.toString() ?: "", style = MaterialTheme.typography.headlineSmall)
    }
}
