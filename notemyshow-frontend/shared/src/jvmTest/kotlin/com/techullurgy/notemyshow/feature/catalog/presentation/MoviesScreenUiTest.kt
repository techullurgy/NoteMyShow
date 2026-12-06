package com.techullurgy.notemyshow.feature.catalog.presentation

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.core.config.AppConfig
import com.techullurgy.notemyshow.core.di.appModules
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.Async
import com.techullurgy.notemyshow.core.result.userMessage
import com.techullurgy.notemyshow.core.storage.InMemoryKeyValueStorage
import com.techullurgy.notemyshow.core.storage.KeyValueStorage
import com.techullurgy.notemyshow.core.viewmodel.ComponentViewModelHost
import com.techullurgy.notemyshow.feature.catalog.domain.MovieFilter
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesAction
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesContent
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesState
import com.techullurgy.notemyshow.testutil.TestData
import com.techullurgy.notemyshow.testutil.themed
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** MoviesContent hosts the city chip, a component ViewModel resolved from Koin, so the demo graph is started. */
@OptIn(ExperimentalTestApi::class)
class MoviesScreenUiTest {
    private val leo = TestData.movie.copy(id = "leo", title = "Leo", languages = listOf("Tamil"), genres = listOf("Action", "Thriller"))
    private val jawan = TestData.movie.copy(id = "jawan", title = "Jawan", languages = listOf("Hindi"), genres = listOf("Drama", "Romance"))
    private val loaded = MoviesState(Async.Success(listOf(leo, jawan)))

    @BeforeTest
    fun koin() {
        startKoin {
            allowOverride(true)
            modules(appModules(AppConfig("https://api.test", useDemoData = true)) + module { single<KeyValueStorage> { InMemoryKeyValueStorage() } })
        }
    }

    @AfterTest
    fun stop() = stopKoin()

    private fun ComposeUiTest.movies(
        state: MoviesState,
        actions: MutableList<MoviesAction> = mutableListOf(),
        opened: MutableList<MovieSummaryDto> = mutableListOf(),
        cityTaps: () -> Unit = {},
    ) = themed { ComponentViewModelHost { MoviesContent(state, { actions += it }, { opened += it }, cityTaps) } }

    @Test
    fun listsMoviesAndFilterChipsAndOpensAMovie() = runComposeUiTest {
        val opened = mutableListOf<MovieSummaryDto>()
        movies(loaded, opened = opened)

        onNodeWithText("Movies").assertIsDisplayed()
        listOf("Tamil", "Hindi", "Action", "Drama").forEach { onNodeWithText(it).assertExists() }
        onNodeWithText("Clear filters").assertDoesNotExist()
        onNode(hasText("Jawan")).performClick()
        assertEquals(listOf(jawan), opened)
    }

    @Test
    fun searchingAndTogglingChipsSendActions() = runComposeUiTest {
        val actions = mutableListOf<MoviesAction>()
        movies(loaded, actions)

        onNodeWithText("Search movies").performTextInput("le")
        onNodeWithText("Tamil").performClick()
        onNodeWithText("Drama").performClick()

        // The state here is fixed, so the field snaps back to "" afterwards; only the real edits matter.
        assertEquals(
            listOf(MoviesAction.Query("le"), MoviesAction.ToggleLanguage("Tamil"), MoviesAction.ToggleGenre("Drama")),
            actions.filterNot { it == MoviesAction.Query("") },
        )
    }

    @Test
    fun activeFilterHidesNonMatchingMoviesAndCanBeCleared() = runComposeUiTest {
        val actions = mutableListOf<MoviesAction>()
        movies(loaded.copy(filter = MovieFilter(languages = setOf("Tamil"))), actions)

        onNodeWithText("Leo").assertExists()
        onNodeWithText("Jawan").assertDoesNotExist()
        onNodeWithText("Clear filters").performClick()
        assertEquals(listOf<MoviesAction>(MoviesAction.ClearFilters), actions)
    }

    @Test
    fun filterWithNoMatchesShowsAnEmptyState() = runComposeUiTest {
        val actions = mutableListOf<MoviesAction>()
        movies(loaded.copy(filter = MovieFilter(query = "zzz")), actions)

        onNodeWithText("No matches").assertIsDisplayed()
        onNodeWithText("Try removing a filter.").assertIsDisplayed()
        // Both the filter row and the empty state offer clearing.
        onAllNodes(hasText("Clear filters")).fetchSemanticsNodes().let { assertEquals(2, it.size) }
    }

    @Test
    fun failureOffersRetry() = runComposeUiTest {
        val actions = mutableListOf<MoviesAction>()
        movies(MoviesState(Async.Failure(AppError.Network)), actions)

        onNodeWithText(AppError.Network.userMessage()).assertIsDisplayed()
        onNodeWithText("Try again").performClick()
        assertEquals(listOf<MoviesAction>(MoviesAction.Retry), actions)
    }

    @Test
    fun loadingShowsNoMovies() = runComposeUiTest {
        movies(MoviesState())

        onNodeWithText("Search movies").assertExists()
        onNodeWithText("Leo").assertDoesNotExist()
    }

    @Test
    fun cityChipOpensTheCityPicker() = runComposeUiTest {
        var taps = 0
        movies(loaded, cityTaps = { taps++ })

        onNodeWithContentDescription("Change city", useUnmergedTree = true).performClick()
        assertTrue(taps == 1)
    }
}
