package com.techullurgy.notemyshow.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techullurgy.notemyshow.core.config.AppConfig
import com.techullurgy.notemyshow.core.designsystem.theme.NoteMyShowTheme
import com.techullurgy.notemyshow.core.storage.PreferencesStore
import com.techullurgy.notemyshow.core.storage.SessionStore
import com.techullurgy.notemyshow.core.storage.ThemeMode
import com.techullurgy.notemyshow.feature.booking.domain.PaymentSimulator
import com.techullurgy.notemyshow.feature.booking.presentation.payment.LocalPaymentLauncher
import com.techullurgy.notemyshow.feature.booking.presentation.payment.TestPaymentController
import com.techullurgy.notemyshow.feature.booking.presentation.payment.TestPaymentSheetHost
import com.techullurgy.notemyshow.feature.booking.presentation.payment.rememberPlatformPaymentLauncher
import org.koin.compose.koinInject

/** Root composable shared by Android, iOS, desktop and web. Koin must already be started. */
@Composable
fun App() {
    val preferences = koinInject<PreferencesStore>()
    val sessionStore = koinInject<SessionStore>()
    val config = koinInject<AppConfig>()
    val simulator = koinInject<PaymentSimulator>()

    val themeMode by preferences.themeMode.collectAsStateWithLifecycle()
    val dark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    NoteMyShowTheme(darkTheme = dark) {
        val testSheet = remember(simulator) { TestPaymentController(simulator) }
        val launcher = rememberPlatformPaymentLauncher(useTestSheet = config.useDemoData, fallback = testSheet)
        val session by sessionStore.session.collectAsStateWithLifecycle()

        CompositionLocalProvider(LocalPaymentLauncher provides launcher) {
            AnimatedContent(
                targetState = session != null,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "authGate",
            ) { signedIn ->
                if (signedIn) MainGraph() else AuthGraph()
            }
            TestPaymentSheetHost(testSheet)
        }
    }
}
