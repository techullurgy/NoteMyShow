package com.techullurgy.notemyshow.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.techullurgy.notemyshow.core.designsystem.templates.NmsSplashScreen
import com.techullurgy.notemyshow.core.designsystem.theme.NoteMyShowTheme
import kotlinx.coroutines.delay

/** How long the in-app splash stays before handing over to the app. */
const val SPLASH_MILLIS = 1_200L

/**
 * Shows [NmsSplashScreen] for [durationMillis], then fades into [content]. Used on iOS, where it
 * continues the native launch screen. Android uses the system splash API instead and the desktop
 * opens a separate splash window. The splash shows once per launch, not again after a configuration change.
 */
@Composable
fun SplashGate(durationMillis: Long = SPLASH_MILLIS, content: @Composable () -> Unit) {
    var done by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!done) {
            delay(durationMillis)
            done = true
        }
    }
    AnimatedContent(
        targetState = done,
        transitionSpec = { fadeIn(tween(400)) togetherWith (fadeOut(tween(400)) + scaleOut(tween(400), targetScale = 1.08f)) },
        label = "splash",
    ) { ready ->
        if (ready) content() else NoteMyShowTheme { NmsSplashScreen() }
    }
}
