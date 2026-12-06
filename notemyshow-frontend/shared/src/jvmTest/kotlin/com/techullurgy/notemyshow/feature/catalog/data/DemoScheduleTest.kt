package com.techullurgy.notemyshow.feature.catalog.data

import com.techullurgy.notemyshow.common.dto.ShowAvailability
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoSchedule
import com.techullurgy.notemyshow.testutil.TestData
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DemoScheduleTest {
    private val date = LocalDate(2026, 12, 5)
    private val theatre = TestData.theatre
    private val shows = DemoSchedule.showsFor(theatre.id, date)

    @Test
    fun everyScreenRunsOneMovieWithOneSlotDarkPerScreen() {
        assertEquals(12, shows.size)
        shows.groupBy { it.screenId }.values.forEach { screen ->
            assertEquals(1, screen.map { it.movieId }.distinct().size)
            assertEquals(4, screen.size)
        }
    }

    @Test
    fun scheduleIsDeterministic() {
        assertEquals(shows, DemoSchedule.showsFor(theatre.id, date))
    }

    @Test
    fun everyIdRoundTripsThroughParse() {
        shows.forEach { show ->
            val key = assertNotNull(DemoSchedule.parse(show.id), show.id)
            assertEquals(show.id, key.id)
            assertEquals(show, DemoSchedule.toShow(key))
        }
    }

    @Test
    fun formatFollowsTheScreen() {
        assertEquals(setOf("2D", "IMAX", "4DX"), shows.map { it.format }.toSet())
        shows.forEach { assertTrue(it.minPriceMinor > 0) }
    }

    @Test
    fun malformedIdsAreRejected() {
        listOf("", "a~b", "a~b~c~d~e~f", "${theatre.id}~x~m~2026-12-05~0", "${theatre.id}~0~m~not-a-date~0").forEach {
            assertNull(DemoSchedule.parse(it), it)
        }
    }

    @Test
    fun idsForShowsThatDoNotExistAreRejected() {
        val real = DemoSchedule.parse(shows.first().id)!!
        val otherMovie = TestData.movies.first { it.id != real.movieId }.id
        listOf(
            real.copy(theatreId = "nowhere-cinema"),
            real.copy(screen = 3),
            real.copy(screen = -1),
            real.copy(slot = 9),
            real.copy(movieId = otherMovie),
            real.copy(movieId = "unknown-movie"),
        ).forEach { assertNull(DemoSchedule.parse(it.id), it.id) }
    }

    @Test
    fun theDarkSlotOfAScreenIsNotBookable() {
        val darkSlotOfScreen0 = DemoSchedule.parse(shows.first { it.id.split("~")[1] == "0" }.id)!!.copy(slot = 3)
        assertNull(DemoSchedule.parse(darkSlotOfScreen0.id))
    }

    @Test
    fun occupancyGrowsWithDemand() {
        val ratios = ShowAvailability.entries.map(DemoSchedule::occupancyRatio)
        assertEquals(ratios.sorted(), ratios)
        assertEquals(1f, DemoSchedule.occupancyRatio(ShowAvailability.SOLD_OUT))
    }
}
