package com.techullurgy.notemyshow.core.mvi

import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class MviViewModelTest : MainDispatcherTest() {
    private class Counter : MviViewModel<Int, String, String>(0) {
        override fun onAction(action: String) {
            when (action) {
                "inc" -> setState { this + 1 }
                else -> sendEvent(action)
            }
        }
    }

    @Test
    fun actionsReduceIntoState() {
        val vm = Counter()
        repeat(3) { vm.onAction("inc") }
        assertEquals(3, vm.state.value)
    }

    @Test
    fun eventsSentBeforeCollectionAreBufferedAndDeliveredInOrder() = runTest(dispatcher) {
        val vm = Counter()
        vm.onAction("first")
        vm.onAction("second")
        advanceUntilIdle()

        assertEquals(listOf("first", "second"), vm.events.take(2).toList())
    }
}
