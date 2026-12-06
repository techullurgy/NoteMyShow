package com.techullurgy.notemyshow.feature.catalog.domain

import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.testutil.FakeClock
import com.techullurgy.notemyshow.testutil.TestData
import com.techullurgy.notemyshow.testutil.preferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MovieFilterTest {
    private fun movie(title: String, languages: List<String>, genres: List<String>): MovieSummaryDto =
        TestData.movie.copy(title = title, languages = languages, genres = genres)

    private val kites = movie("Kite Festival", listOf("Tamil", "Hindi"), listOf("Comedy", "Family"))
    private val storm = movie("Monsoon Storm", listOf("English"), listOf("Action"))

    @Test
    fun emptyFilterMatchesEverythingAndIsInactive() {
        val filter = MovieFilter()
        assertTrue(filter.matches(kites) && filter.matches(storm))
        assertFalse(filter.isActive)
    }

    @Test
    fun languagesAndGenresMatchAnyOfTheSelected() {
        assertTrue(MovieFilter(languages = setOf("Hindi", "Telugu")).matches(kites))
        assertFalse(MovieFilter(languages = setOf("Telugu")).matches(kites))
        assertTrue(MovieFilter(genres = setOf("Action", "Horror")).matches(storm))
        assertFalse(MovieFilter(genres = setOf("Horror")).matches(storm))
    }

    @Test
    fun allCriteriaMustHoldTogether() {
        val filter = MovieFilter(languages = setOf("Tamil"), genres = setOf("Action"))
        assertFalse(filter.matches(kites))
        assertFalse(filter.matches(storm))
    }

    @Test
    fun queryIsTrimmedCaseInsensitiveAndPartial() {
        assertTrue(MovieFilter(query = "  FEST ").matches(kites))
        assertFalse(MovieFilter(query = "fest").matches(storm))
        assertTrue(MovieFilter(query = "   ").matches(storm))
    }

    @Test
    fun blankQueryDoesNotActivateTheFilter() {
        assertFalse(MovieFilter(query = "  ").isActive)
        assertTrue(MovieFilter(query = "a").isActive)
        assertTrue(MovieFilter(languages = setOf("Tamil")).isActive)
        assertTrue(MovieFilter(genres = setOf("Action")).isActive)
    }

    @Test
    fun optionsAreDistinctAndSorted() {
        val options = FilterOptions.from(listOf(storm, kites, kites))
        assertEquals(listOf("English", "Hindi", "Tamil"), options.languages)
        assertEquals(listOf("Action", "Comedy", "Family"), options.genres)
        assertEquals(FilterOptions(emptyList(), emptyList()), FilterOptions.from(emptyList()))
    }
}

class BookableDatesTest {
    private fun clockAt(date: LocalDate) = FakeClock(date.atStartOfDayIn(TimeZone.currentSystemDefault()))

    @Test
    fun aWeekStartingToday() {
        val dates = GetBookableDatesUseCase(clockAt(LocalDate(2026, 12, 5)))()
        assertEquals(7, dates.size)
        assertEquals(LocalDate(2026, 12, 5), dates.first())
        assertEquals(LocalDate(2026, 12, 11), dates.last())
    }

    @Test
    fun windowRollsOverMonthsAndYears() {
        val dates = GetBookableDatesUseCase(clockAt(LocalDate(2026, 12, 30)), days = 4)()
        assertEquals(listOf(LocalDate(2026, 12, 30), LocalDate(2026, 12, 31), LocalDate(2027, 1, 1), LocalDate(2027, 1, 2)), dates)
    }

    @Test
    fun singleDayWindowIsJustToday() {
        assertEquals(listOf(LocalDate(2028, 2, 29)), GetBookableDatesUseCase(clockAt(LocalDate(2028, 2, 29)), days = 1)())
    }

    @Test
    fun emptyWindowIsAProgrammingError() {
        assertFailsWith<IllegalArgumentException> { GetBookableDatesUseCase(FakeClock(), days = 0) }
    }
}

class CityPreferenceTest {
    @Test
    fun fallsBackToTheDefaultCity() = runTest {
        assertEquals(ObserveSelectedCityUseCase.DEFAULT_CITY_ID, ObserveSelectedCityUseCase(preferences())().first())
    }

    @Test
    fun selectingACityPersistsAndPublishesIt() = runTest {
        val prefs = preferences()
        SelectCityUseCase(prefs)("kochi")
        assertEquals("kochi", ObserveSelectedCityUseCase(prefs)().first())
        assertEquals("kochi", prefs.cityId.value)
    }
}
