package com.techullurgy.notemyshow.app

import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.techullurgy.notemyshow.core.viewmodel.rememberComponentViewModelNavEntryDecorator
import com.techullurgy.notemyshow.core.designsystem.molecules.MessageState
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsIcons
import com.techullurgy.notemyshow.core.navigation.BookingFlowRoute
import com.techullurgy.notemyshow.core.navigation.CityPickerRoute
import com.techullurgy.notemyshow.core.navigation.HomeRoute
import com.techullurgy.notemyshow.core.navigation.MovieDetailsRoute
import com.techullurgy.notemyshow.core.navigation.MoviesRoute
import com.techullurgy.notemyshow.core.navigation.Navigator
import com.techullurgy.notemyshow.core.navigation.ProfileRoute
import com.techullurgy.notemyshow.core.navigation.ShowPickerRoute
import com.techullurgy.notemyshow.core.navigation.TheatreDetailsRoute
import com.techullurgy.notemyshow.core.navigation.TheatresRoute
import com.techullurgy.notemyshow.feature.booking.presentation.flow.BookingFlow
import com.techullurgy.notemyshow.feature.catalog.presentation.city.CityPickerScreen
import com.techullurgy.notemyshow.feature.catalog.presentation.home.HomeScreen
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieDetailsScreen
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesScreen
import com.techullurgy.notemyshow.feature.catalog.presentation.showpicker.ShowPickerScreen
import com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails.TheatreDetailsScreen
import com.techullurgy.notemyshow.feature.catalog.presentation.theatres.TheatresScreen
import com.techullurgy.notemyshow.feature.profile.presentation.ProfileScreen

/**
 * Cinemas use a Material list-detail scene: list and details side by side on expanded windows,
 * stacked on phones. Detail panes drop their back arrow when shown beside the list.
 */
@Composable
internal fun MainNavDisplay(backStack: NavBackStack<NavKey>, navigator: Navigator, twoPane: Boolean) {
    val listDetail = rememberListDetailSceneStrategy<NavKey>()
    val back: () -> Unit = { navigator.back() }
    val selectedTheatre = (backStack.lastOrNull() as? TheatreDetailsRoute)?.theatreId

    NavDisplay(
        backStack = backStack,
        onBack = back,
        sceneStrategies = listOf(listDetail),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
            rememberComponentViewModelNavEntryDecorator(),
        ),
        transitionSpec = forwardTransition,
        popTransitionSpec = backTransition,
        predictivePopTransitionSpec = { backTransition() },
        entryProvider = entryProvider {
            entry<HomeRoute> {
                HomeScreen(
                    onMovieClick = { navigator.navigate(MovieDetailsRoute(it.id)) },
                    onTheatreClick = { navigator.navigate(TheatreDetailsRoute(it.id)) },
                    onSeeAllMovies = { navigator.switchTo(MoviesRoute) },
                    onSeeAllTheatres = { navigator.switchTo(TheatresRoute) },
                    onChangeCity = { navigator.navigate(CityPickerRoute) },
                )
            }
            entry<MoviesRoute> {
                MoviesScreen(
                    onMovieClick = { navigator.navigate(MovieDetailsRoute(it.id)) },
                    onChangeCity = { navigator.navigate(CityPickerRoute) },
                )
            }
            entry<MovieDetailsRoute> { key ->
                MovieDetailsScreen(
                    movieId = key.movieId,
                    onBack = back,
                    onBook = { navigator.navigate(ShowPickerRoute(it.summary.id, it.summary.title)) },
                )
            }
            entry<ShowPickerRoute> { key ->
                ShowPickerScreen(
                    movieId = key.movieId,
                    movieTitle = key.movieTitle,
                    onBack = back,
                    onShowClick = { show, theatre -> navigator.openBooking(show.id, key.movieTitle, theatre.name) },
                )
            }
            entry<TheatresRoute>(
                metadata = ListDetailSceneStrategy.listPane(
                    detailPlaceholder = {
                        MessageState("Pick a cinema", "Showtimes and screens appear here.", icon = NmsIcons.Screen)
                    },
                ),
            ) {
                TheatresScreen(
                    selectedTheatreId = selectedTheatre,
                    onTheatreClick = { theatre ->
                        val detail = TheatreDetailsRoute(theatre.id)
                        if (backStack.lastOrNull() is TheatreDetailsRoute) navigator.replaceTop(detail) else navigator.navigate(detail)
                    },
                    onChangeCity = { navigator.navigate(CityPickerRoute) },
                )
            }
            entry<TheatreDetailsRoute>(metadata = ListDetailSceneStrategy.detailPane()) { key ->
                val besideList = twoPane && backStack.getOrNull(backStack.lastIndex - 1) is TheatresRoute
                TheatreDetailsScreen(
                    theatreId = key.theatreId,
                    onBack = back.takeUnless { besideList },
                    onShowClick = { show, movie, theatre -> navigator.openBooking(show.id, movie.title, theatre.name) },
                )
            }
            entry<ProfileRoute> { ProfileScreen(onChangeCity = { navigator.navigate(CityPickerRoute) }) }
            entry<CityPickerRoute> { CityPickerScreen(onDone = back) }
            entry<BookingFlowRoute> { key -> BookingFlow(key, onExit = back) }
        },
    )
}
