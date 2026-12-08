package com.techullurgy.notemyshow.core.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Unidirectional data flow base: UI sends [A]ctions, the ViewModel reduces them into a single
 * immutable [S]tate and emits one-off [E]vents (navigation, snackbars) through a channel.
 */
abstract class MviViewModel<S, A, E>(initialState: S) : ViewModel() {

    val state: StateFlow<S>
        field = MutableStateFlow(initialState)

    private val eventChannel = Channel<E>(Channel.BUFFERED)
    val events: Flow<E> = eventChannel.receiveAsFlow()

    protected val currentState: S get() = state.value

    abstract fun onAction(action: A)

    protected fun setState(reducer: S.() -> S) {
        state.update(reducer)
    }

    protected fun sendEvent(event: E) {
        viewModelScope.launch { eventChannel.send(event) }
    }
}
