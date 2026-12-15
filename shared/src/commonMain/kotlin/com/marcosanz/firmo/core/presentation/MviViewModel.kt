package com.marcosanz.firmo.core.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVI base class:
 * - the screen sends user intents through [onAction] (a `sealed interface Action`);
 * - the ViewModel exposes an immutable [state];
 * - one-off effects (navigation, snackbars…) are emitted through [events] (a `sealed interface Event`).
 *
 * @param initialState state exposed before any update.
 */
abstract class MviViewModel<State, Action, Event>(initialState: State) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    private val _events = Channel<Event>(Channel.BUFFERED)
    val events: Flow<Event> = _events.receiveAsFlow()

    /** Entry point for every user intent coming from the screen. */
    abstract fun onAction(action: Action)

    /** Atomically replaces the current state with the result of [reducer]. */
    protected fun updateState(reducer: State.() -> State) {
        _state.update(reducer)
    }

    /** Emits a one-off [event]; it is buffered until the screen collects it. */
    protected fun sendEvent(event: Event) {
        viewModelScope.launch { _events.send(event) }
    }
}
