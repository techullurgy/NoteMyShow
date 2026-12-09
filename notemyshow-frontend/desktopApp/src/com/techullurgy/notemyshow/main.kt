package com.techullurgy.notemyshow

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.techullurgy.notemyshow.app.App
import com.techullurgy.notemyshow.app.SPLASH_MILLIS
import com.techullurgy.notemyshow.app.initKoin
import com.techullurgy.notemyshow.core.config.AppConfig
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsLogo
import com.techullurgy.notemyshow.core.designsystem.templates.NmsSplashScreen
import com.techullurgy.notemyshow.core.designsystem.theme.NoteMyShowTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

/** Run with -Dnms.demo=false -Dnms.baseUrl=http://localhost:8080 to use the backend. */
fun main() = application {
    val appIcon = rememberVectorPainter(NmsLogo.AppIcon)
    var ready by remember { mutableStateOf(false) }

    // Start Koin off the UI thread while the splash shows, and keep the splash up for at least SPLASH_MILLIS.
    LaunchedEffect(Unit) {
        val started = TimeSource.Monotonic.markNow()
        withContext(Dispatchers.Default) { initKoin(config()) }
        delay((SPLASH_MILLIS.milliseconds - started.elapsedNow()).coerceAtLeast(Duration.ZERO))
        ready = true
    }

    if (!ready) {
        Window(
            onCloseRequest = ::exitApplication,
            title = "NoteMyShow",
            icon = appIcon,
            undecorated = true,
            transparent = true,
            resizable = false,
            alwaysOnTop = true,
            state = rememberWindowState(position = WindowPosition(Alignment.Center), size = DpSize(480.dp, 320.dp)),
        ) {
            NoteMyShowTheme {
                NmsSplashScreen(Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)), logoSize = 128.dp)
            }
        }
    } else {
        Window(
            onCloseRequest = ::exitApplication,
            title = "NoteMyShow",
            icon = appIcon,
            state = rememberWindowState(position = WindowPosition(Alignment.Center), width = 1280.dp, height = 820.dp),
        ) {
            App()
        }
    }
}

private fun config() = AppConfig(
    baseUrl = System.getProperty("nms.baseUrl") ?: "http://localhost:8080",
    useDemoData = System.getProperty("nms.demo")?.toBooleanStrictOrNull() ?: true,
)
