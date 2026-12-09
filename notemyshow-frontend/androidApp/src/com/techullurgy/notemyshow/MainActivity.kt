package com.techullurgy.notemyshow

import android.os.Build
import android.os.Bundle
import android.view.animation.AccelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.splashscreen.SplashScreenViewProvider
import com.techullurgy.notemyshow.app.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Brand splash (Theme.NoteMyShow.Starting) on every API level; must run before super.onCreate.
        installSplashScreen().setOnExitAnimationListener(::animateSplashExit)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // The navigation suite paints its own bar colour all the way down.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.isNavigationBarContrastEnforced = false
        setContent { App() }
    }

    /** The ticket grows slightly and fades with the Ember backdrop, revealing the app. */
    private fun animateSplashExit(splash: SplashScreenViewProvider) {
        val interpolator = AccelerateInterpolator()
        splash.iconView.animate()
            .scaleX(1.25f).scaleY(1.25f)
            .setDuration(EXIT_MILLIS).setInterpolator(interpolator)
            .start()
        splash.view.animate()
            .alpha(0f)
            .setDuration(EXIT_MILLIS).setInterpolator(interpolator)
            .withEndAction(splash::remove)
            .start()
    }

    private companion object {
        const val EXIT_MILLIS = 350L
    }
}
