package com.techullurgy.notemyshow.core

import androidx.navigation3.runtime.NavKey
import com.techullurgy.notemyshow.core.navigation.CheckoutRoute
import com.techullurgy.notemyshow.core.navigation.HomeRoute
import com.techullurgy.notemyshow.core.navigation.MovieDetailsRoute
import com.techullurgy.notemyshow.core.navigation.MoviesRoute
import com.techullurgy.notemyshow.core.navigation.Navigator
import com.techullurgy.notemyshow.core.navigation.PaymentResultRoute
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NavigatorEdgeTest {
    @Test
    fun emptyStackHasNoCurrentAndCannotGoBack() {
        val navigator = Navigator(mutableListOf())
        assertNull(navigator.current)
        assertFalse(navigator.back())
    }

    @Test
    fun navigatingToTheCurrentDestinationIsIgnored() {
        val stack = mutableListOf<NavKey>(HomeRoute)
        val navigator = Navigator(stack)

        navigator.navigate(MovieDetailsRoute("m1"))
        navigator.navigate(MovieDetailsRoute("m1"))
        navigator.navigate(MovieDetailsRoute("m2"))

        assertEquals(listOf(HomeRoute, MovieDetailsRoute("m1"), MovieDetailsRoute("m2")), stack)
    }

    @Test
    fun backPopsUntilTheRootAndThenRefuses() {
        val stack = mutableListOf<NavKey>(HomeRoute, MovieDetailsRoute("m1"))
        val navigator = Navigator(stack)

        assertTrue(navigator.back())
        assertFalse(navigator.back())
        assertEquals(listOf<NavKey>(HomeRoute), stack)
    }

    @Test
    fun switchToResetsTheStackButIsANoOpOnTheSameRoot() {
        val stack = mutableListOf<NavKey>(HomeRoute)
        val navigator = Navigator(stack)

        navigator.switchTo(HomeRoute)
        assertEquals(listOf<NavKey>(HomeRoute), stack)

        navigator.navigate(MovieDetailsRoute("m1"))
        navigator.switchTo(HomeRoute)
        assertEquals(listOf<NavKey>(HomeRoute), stack)

        navigator.switchTo(MoviesRoute)
        assertEquals(listOf<NavKey>(MoviesRoute), stack)
    }

    @Test
    fun replaceTopSwapsTheLastEntryOrAddsToAnEmptyStack() {
        val stack = mutableListOf<NavKey>(CheckoutRoute("b1"))
        val navigator = Navigator(stack)

        navigator.replaceTop(PaymentResultRoute("b1"))
        assertEquals(listOf<NavKey>(PaymentResultRoute("b1")), stack)

        stack.clear()
        navigator.replaceTop(HomeRoute)
        assertEquals(listOf<NavKey>(HomeRoute), stack)
    }
}
