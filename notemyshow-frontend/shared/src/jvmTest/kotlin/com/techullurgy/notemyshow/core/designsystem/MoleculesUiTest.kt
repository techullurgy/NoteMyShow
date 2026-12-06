package com.techullurgy.notemyshow.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.notemyshow.common.dto.ShowAvailability
import com.techullurgy.notemyshow.core.designsystem.molecules.DateChip
import com.techullurgy.notemyshow.core.designsystem.molecules.ErrorState
import com.techullurgy.notemyshow.core.designsystem.molecules.MessageState
import com.techullurgy.notemyshow.core.designsystem.molecules.MovieCard
import com.techullurgy.notemyshow.core.designsystem.molecules.OtpInput
import com.techullurgy.notemyshow.core.designsystem.molecules.PriceRow
import com.techullurgy.notemyshow.core.designsystem.molecules.SectionHeader
import com.techullurgy.notemyshow.core.designsystem.molecules.ShowTimeChip
import com.techullurgy.notemyshow.core.designsystem.molecules.TheatreCard
import com.techullurgy.notemyshow.core.format.Formatters
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.TestData
import com.techullurgy.notemyshow.testutil.themed
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MoleculesUiTest {

    @Test
    fun dateChipShowsWeekdayDayAndMonth() = runComposeUiTest {
        var clicks = 0
        themed { DateChip(LocalDate(2026, 12, 5), selected = false, onClick = { clicks++ }) }

        onNodeWithText("SAT").assertIsDisplayed()
        onNodeWithText("DEC").assertIsDisplayed()
        onNodeWithText("5").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun showTimeChipShowsTimeAndFormatAndClicks() = runComposeUiTest {
        var clicks = 0
        themed { ShowTimeChip(Fixtures.show, onClick = { clicks++ }) }

        onNodeWithText("2D").assertIsDisplayed()
        onNodeWithText(Formatters.time(Fixtures.show.startsAt)).performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun soldOutShowCannotBeTapped() = runComposeUiTest {
        var clicks = 0
        val soldOut = Fixtures.show.copy(availability = ShowAvailability.SOLD_OUT)
        themed { ShowTimeChip(soldOut, onClick = { clicks++ }) }

        onNodeWithText(Formatters.time(soldOut.startsAt), useUnmergedTree = true).assertExists()
        onNodeWithText("2D", useUnmergedTree = true).performClick()
        assertEquals(0, clicks)
    }

    @Test
    fun everyBookableAvailabilityIsEnabled() = runComposeUiTest {
        val shows = listOf(ShowAvailability.AVAILABLE, ShowAvailability.FAST_FILLING, ShowAvailability.ALMOST_FULL)
            .mapIndexed { i, a -> Fixtures.show.copy(id = "s$i", format = "F$i", availability = a) }
        themed { Column { shows.forEach { ShowTimeChip(it, {}) } } }

        shows.forEach { onNodeWithText(it.format).assertIsEnabled() }
    }

    @Test
    fun priceRowShowsLabelAndValue() = runComposeUiTest {
        themed {
            Column {
                PriceRow("Tickets (2)", "₹400")
                PriceRow("Amount payable", "₹470.80", emphasized = true)
            }
        }

        listOf("Tickets (2)", "₹400", "Amount payable", "₹470.80").forEach { onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun sectionHeaderUppercasesEyebrowAndRunsAction() = runComposeUiTest {
        var clicks = 0
        themed { SectionHeader("Recommended", eyebrow = "Now showing", actionLabel = "See all", onAction = { clicks++ }) }

        onNodeWithText("NOW SHOWING").assertIsDisplayed()
        onNodeWithText("Recommended").assertIsDisplayed()
        onNodeWithText("See all").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun sectionHeaderWithoutActionHasNoButton() = runComposeUiTest {
        themed { SectionHeader("Recommended") }

        onNodeWithText("Recommended").assertIsDisplayed()
        onNodeWithText("See all").assertDoesNotExist()
    }

    @Test
    fun errorStateOffersRetry() = runComposeUiTest {
        var retries = 0
        themed { ErrorState("No internet", onRetry = { retries++ }) }

        onNodeWithText("Oops").assertIsDisplayed()
        onNodeWithText("No internet").assertIsDisplayed()
        onNodeWithText("Try again").performClick()
        assertEquals(1, retries)
    }

    @Test
    fun messageStateWithoutActionShowsNoButton() = runComposeUiTest {
        themed { MessageState("No shows", "Pick another date.") }

        onNodeWithText("No shows").assertIsDisplayed()
        onNodeWithText("Pick another date.").assertIsDisplayed()
        onNodeWithText("Try again").assertDoesNotExist()
    }

    @Test
    fun movieCardShowsTitleGenresAndRating() = runComposeUiTest {
        var clicks = 0
        val movie = TestData.movie.copy(title = "Leo", genres = listOf("Action", "Drama"), rating = 8.25, votes = 1_200)
        themed { MovieCard(movie, onClick = { clicks++ }) }

        onNodeWithText("Action / Drama", useUnmergedTree = true).assertExists()
        onNodeWithText("8.2  •  1.2K", useUnmergedTree = true).assertExists()
        onNodeWithText("Leo", useUnmergedTree = true).performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun theatreCardShowsDistanceCancellableAndAtMostThreeAmenities() = runComposeUiTest {
        val theatre = TestData.theatre.copy(
            name = "PVR Grand", address = "Anna Nagar", distanceKm = 3.47, cancellationAvailable = true,
            amenities = listOf("Parking", "Food", "Recliners", "Wheelchair"),
        )
        themed { TheatreCard(theatre, onClick = {}) }

        onNodeWithText("3.4 km  •  Anna Nagar", useUnmergedTree = true).assertExists()
        onNodeWithText("Cancellable", useUnmergedTree = true).assertExists()
        listOf("Parking", "Food", "Recliners").forEach { onNodeWithText(it, useUnmergedTree = true).assertExists() }
        onNodeWithText("Wheelchair", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun theatreCardWithoutDistanceOrCancellationShowsAddressOnly() = runComposeUiTest {
        val theatre = TestData.theatre.copy(address = "T Nagar", distanceKm = null, cancellationAvailable = false, amenities = emptyList())
        themed { TheatreCard(theatre, onClick = {}) }

        onNodeWithText("T Nagar", useUnmergedTree = true).assertExists()
        onNodeWithText("Cancellable", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun otpInputKeepsDigitsOnlyAndCapsLength() = runComposeUiTest {
        var code by mutableStateOf("")
        themed { OtpInput(code, length = 4, onCodeChange = { code = it }) }

        onNode(hasSetTextAction()).performTextReplacement("1a2-3 4567")
        waitForIdle()
        assertEquals("1234", code)
    }

    @Test
    fun otpInputRejectsLettersEntirely() = runComposeUiTest {
        var code by mutableStateOf("12")
        themed { OtpInput(code, length = 6, onCodeChange = { code = it }) }

        onNode(hasSetTextAction()).performTextReplacement("abc")
        waitForIdle()
        assertEquals("", code)
    }
}
