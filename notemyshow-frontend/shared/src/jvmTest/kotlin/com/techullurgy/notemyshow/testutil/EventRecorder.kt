package com.techullurgy.notemyshow.testutil

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher

/** Collects one-off events for the whole test, like a screen would. */
@OptIn(ExperimentalCoroutinesApi::class)
fun <E> TestScope.record(events: Flow<E>): List<E> {
    val seen = mutableListOf<E>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { events.collect { seen += it } }
    return seen
}
