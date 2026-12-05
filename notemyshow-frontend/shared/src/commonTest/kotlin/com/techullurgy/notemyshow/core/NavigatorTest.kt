package com.techullurgy.notemyshow.core

import androidx.navigation3.runtime.NavKey
import com.techullurgy.notemyshow.core.navigation.HomeRoute
import com.techullurgy.notemyshow.core.navigation.MovieDetailsRoute
import com.techullurgy.notemyshow.core.navigation.Navigator
import com.techullurgy.notemyshow.core.navigation.TheatresRoute
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class NavigatorTest {
    private val stack = mutableListOf<NavKey>(HomeRoute)
    private val navigator = Navigator(stack)

    @Test
    fun navigateIgnoresDuplicateTop() {
        navigator.navigate(MovieDetailsRoute("m1"))
        navigator.navigate(MovieDetailsRoute("m1"))
        assertEquals(listOf(HomeRoute, MovieDetailsRoute("m1")), stack)
    }

    @Test
    fun backNeverPopsTheRoot() {
        assertFalse(navigator.back())
        assertEquals(listOf<NavKey>(HomeRoute), stack)
    }

    @Test
    fun switchToResetsStackToTopLevelRoute() {
        navigator.navigate(MovieDetailsRoute("m1"))
        navigator.switchTo(TheatresRoute)
        assertEquals(listOf<NavKey>(TheatresRoute), stack)
    }
}
