package com.techullurgy.notemyshow.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.window.core.layout.WindowSizeClass
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsIcons
import com.techullurgy.notemyshow.core.navigation.BookingFlowRoute
import com.techullurgy.notemyshow.core.navigation.HomeRoute
import com.techullurgy.notemyshow.core.navigation.MoviesRoute
import com.techullurgy.notemyshow.core.navigation.NavSavedStateConfiguration
import com.techullurgy.notemyshow.core.navigation.Navigator
import com.techullurgy.notemyshow.core.navigation.ProfileRoute
import com.techullurgy.notemyshow.core.navigation.TheatresRoute
import com.techullurgy.notemyshow.core.navigation.TopLevelRoute

private data class TopLevelItem(val route: TopLevelRoute, val label: String, val icon: ImageVector)

private val TopLevelItems = listOf(
    TopLevelItem(HomeRoute, "Home", Icons.Filled.Home),
    TopLevelItem(MoviesRoute, "Movies", NmsIcons.Clapper),
    TopLevelItem(TheatresRoute, "Cinemas", NmsIcons.Screen),
    TopLevelItem(ProfileRoute, "Profile", Icons.Filled.Person),
)

/**
 * Signed-in graph: an adaptive navigation suite (bar → rail → drawer by window size) around a
 * Nav3 display. The suite hides during the immersive booking flow.
 */
@Composable
internal fun MainGraph() {
    val backStack = rememberNavBackStack(NavSavedStateConfiguration, HomeRoute)
    val navigator = remember(backStack) { Navigator(backStack) }
    val root = backStack.firstOrNull() as? TopLevelRoute ?: HomeRoute
    val immersive = backStack.lastOrNull() is BookingFlowRoute
    val suiteState = rememberNavigationSuiteScaffoldState()
    LaunchedEffect(immersive) { if (immersive) suiteState.hide() else suiteState.show() }

    val twoPane = currentWindowAdaptiveInfo().windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)

    NavigationSuiteScaffold(
        state = suiteState,
        navigationSuiteItems = {
            TopLevelItems.forEach { item ->
                item(
                    selected = item.route == root,
                    onClick = { navigator.switchTo(item.route) },
                    icon = { Icon(item.icon, contentDescription = null) },
                    label = { Text(item.label) },
                )
            }
        },
    ) {
        MainNavDisplay(backStack, navigator, twoPane)
    }
}

internal fun Navigator.openBooking(showId: String, movieTitle: String, theatreName: String) =
    navigate(BookingFlowRoute(showId, movieTitle, theatreName))

