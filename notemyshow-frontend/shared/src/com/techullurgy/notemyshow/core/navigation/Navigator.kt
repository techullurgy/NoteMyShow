package com.techullurgy.notemyshow.core.navigation

import androidx.navigation3.runtime.NavKey

/** Thin, testable wrapper over a Nav3 back stack (screens never touch the list directly). */
class Navigator(private val backStack: MutableList<NavKey>) {

    val current: NavKey? get() = backStack.lastOrNull()

    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) backStack.add(key)
    }

    /** Returns false when there is nothing left to pop (the host should handle exit). */
    fun back(): Boolean {
        if (backStack.size <= 1) return false
        backStack.removeAt(backStack.lastIndex)
        return true
    }

    /** Switches top-level destination, resetting the stack to it (single back stack per tab). */
    fun switchTo(root: NavKey) {
        if (backStack.firstOrNull() == root && backStack.size == 1) return
        backStack.clear()
        backStack.add(root)
    }

    fun replaceTop(key: NavKey) {
        if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex)
        backStack.add(key)
    }
}
