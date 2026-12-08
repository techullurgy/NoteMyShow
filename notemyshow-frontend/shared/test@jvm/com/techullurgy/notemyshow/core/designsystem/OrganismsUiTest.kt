package com.techullurgy.notemyshow.core.designsystem

import androidx.compose.material3.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.notemyshow.common.dto.ShowAvailability
import com.techullurgy.notemyshow.core.designsystem.organisms.ActionBar
import com.techullurgy.notemyshow.core.designsystem.organisms.DateStrip
import com.techullurgy.notemyshow.core.designsystem.organisms.ShowTimesFlow
import com.techullurgy.notemyshow.core.designsystem.templates.NmsScreen
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.themed
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class OrganismsUiTest {

    @Test
    fun actionBarShowsSummaryAndRunsAction() = runComposeUiTest {
        var clicks = 0
        themed { ActionBar("₹400", "2/2 · A4, A5", "Proceed", onAction = { clicks++ }) }

        onNodeWithText("₹400").assertIsDisplayed()
        onNodeWithText("2/2 · A4, A5").assertIsDisplayed()
        onNodeWithText("Proceed").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun disabledActionBarIgnoresTaps() = runComposeUiTest {
        var clicks = 0
        themed { ActionBar("₹200", null, "Pick 1 more", onAction = { clicks++ }, enabled = false) }

        onNodeWithText("Pick 1 more").assertIsNotEnabled().performClick()
        assertEquals(0, clicks)
    }

    @Test
    fun loadingActionBarHidesLabel() = runComposeUiTest {
        themed { ActionBar("₹200", null, "Proceed", onAction = {}, loading = true) }

        onNodeWithText("₹200").assertIsDisplayed()
        onNodeWithText("Proceed").assertDoesNotExist()
    }

    @Test
    fun dateStripReportsTheTappedDate() = runComposeUiTest {
        val dates = (5..7).map { LocalDate(2026, 12, it) }
        val picked = mutableListOf<LocalDate>()
        themed { DateStrip(dates, selected = dates.first(), onSelect = { picked += it }) }

        onNodeWithText("6").performClick()
        onNodeWithText("5").performClick()

        assertEquals(listOf(dates[1], dates[0]), picked)
    }

    @Test
    fun showTimesFlowReportsOnlyBookableShows() = runComposeUiTest {
        val open = Fixtures.show.copy(id = "open", format = "IMAX")
        val full = Fixtures.show.copy(id = "full", format = "4DX", availability = ShowAvailability.SOLD_OUT)
        val tapped = mutableListOf<String>()
        themed { ShowTimesFlow(listOf(open, full), onShowClick = { tapped += it.id }) }

        onNodeWithText("IMAX").performClick()
        onNodeWithText("4DX", useUnmergedTree = true).performClick()

        assertEquals(listOf("open"), tapped)
    }

    @Test
    fun screenShowsTitleSubtitleBackAndContent() = runComposeUiTest {
        var backs = 0
        themed {
            NmsScreen(title = "Movies", subtitle = "Chennai", onBack = { backs++ }) { Text("Body") }
        }

        onNodeWithText("Movies").assertIsDisplayed()
        onNodeWithText("Chennai").assertIsDisplayed()
        onNodeWithText("Body").assertIsDisplayed()
        onNodeWithContentDescription("Back").performClick()
        assertEquals(1, backs)
    }

    @Test
    fun rootScreenHasNoBackButton() = runComposeUiTest {
        themed { NmsScreen(title = "Home") { Text("Body") } }

        onNodeWithContentDescription("Back").assertDoesNotExist()
    }
}
