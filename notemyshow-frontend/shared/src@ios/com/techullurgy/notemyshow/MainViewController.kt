package com.techullurgy.notemyshow

import androidx.compose.ui.window.ComposeUIViewController
import com.techullurgy.notemyshow.app.App
import com.techullurgy.notemyshow.app.SplashGate
import com.techullurgy.notemyshow.app.initKoin

private val koinStarted by lazy { initKoin() }

fun MainViewController() = ComposeUIViewController(configure = { koinStarted }) {
    // Continues the native launch screen (Info.plist UILaunchScreen), then fades into the app.
    SplashGate { App() }
}
