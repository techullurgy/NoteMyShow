package com.techullurgy.notemyshow.testutil

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import com.techullurgy.notemyshow.core.designsystem.theme.NoteMyShowTheme

/** Every UI test renders inside the app theme, light by default. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.themed(dark: Boolean = false, content: @Composable () -> Unit) =
    setContent { NoteMyShowTheme(darkTheme = dark, content = content) }
