package com.zuari.health.presentation.mvi

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Base ScreenModel for MVI pattern using Voyager.
 *
 * Subclasses implement [handleIntent] to update state or send effects.
 *
 * Usage:
 * ```
 * class HomeScreenModel : BaseMVIScreenModel<HomeState, HomeIntent, HomeEffect>(
 *     initialState = HomeState()
 * ) {
 *     override fun handleIntent(intent: HomeIntent) = when (intent) {
 *         HomeIntent.Load -> loadData()
 *     }
 * }
 * ```
 */
abstract class BaseMVIScreenModel<S : MVIState, I : MVIIntent, E : MVIEffect>(
    initialState: S
) : ScreenModel, MVIStore<S, I, E> {

    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<S> = _state.asStateFlow()

    private val _effect = Channel<E>(Channel.BUFFERED)
    override val effect = _effect.receiveAsFlow()

    /** Dispatch an intent to be processed */
    override fun dispatch(intent: I) {
        screenModelScope.launch {
            handleIntent(intent)
        }
    }

    /** Subclasses implement this to handle intents */
    protected abstract fun handleIntent(intent: I)

    /** Update state immutably */
    protected fun updateState(update: S.() -> S) {
        _state.update { it.update() }
    }

    /** Send a one-shot side effect */
    protected fun sendEffect(effect: E) {
        screenModelScope.launch {
            _effect.send(effect)
        }
    }

    /** Launch a coroutine within the screen model scope */
    protected fun launch(block: suspend () -> Unit) {
        screenModelScope.launch { block() }
    }
}
