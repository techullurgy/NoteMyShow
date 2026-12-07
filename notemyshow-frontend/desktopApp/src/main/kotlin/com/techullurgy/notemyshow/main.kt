package com.techullurgy.notemyshow

import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.techullurgy.notemyshow.app.App
import com.techullurgy.notemyshow.app.initKoin
import com.techullurgy.notemyshow.core.config.AppConfig
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsLogo

/** Run with -Dnms.demo=false -Dnms.baseUrl=http://localhost:8080 to use the backend. */
fun main() {
    initKoin(
        AppConfig(
            baseUrl = System.getProperty("nms.baseUrl") ?: "http://localhost:8080",
            useDemoData = System.getProperty("nms.demo")?.toBooleanStrictOrNull() ?: true,
        ),
    )
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "NoteMyShow",
            icon = rememberVectorPainter(NmsLogo.AppIcon),
            state = rememberWindowState(width = 1280.dp, height = 820.dp),
        ) {
            App()
        }
    }
}
