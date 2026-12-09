package com.techullurgy.notemyshow.core.designsystem

import androidx.compose.material3.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.notemyshow.app.SPLASH_MILLIS
import com.techullurgy.notemyshow.app.SplashGate
import com.techullurgy.notemyshow.core.designsystem.templates.NmsSplashScreen
import com.techullurgy.notemyshow.core.designsystem.templates.SPLASH_DESCRIPTION
import com.techullurgy.notemyshow.testutil.themed
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class SplashUiTest {
    @Test
    fun splashShowsTheWordmarkAndDescribesItself() = runComposeUiTest {
        themed { NmsSplashScreen() }

        onNodeWithContentDescription(SPLASH_DESCRIPTION).assertIsDisplayed()
        onNodeWithText("NoteMyShow").assertExists()
        onNodeWithText("Movies · Shows · Tickets").assertExists()
    }

    @Test
    fun gateShowsTheSplashThenHandsOverToTheApp() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { SplashGate { Text("Home") } }

        mainClock.advanceTimeBy(SPLASH_MILLIS / 2)
        onNodeWithContentDescription(SPLASH_DESCRIPTION).assertExists()
        onNodeWithText("Home").assertDoesNotExist()

        mainClock.advanceTimeBy(SPLASH_MILLIS)
        onNodeWithText("Home").assertIsDisplayed()
        onNodeWithContentDescription(SPLASH_DESCRIPTION).assertDoesNotExist()
    }
}
