package com.zuari.health.presentation.mvi

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * MVI Architecture Base Contracts
 *
 * Model  → State (immutable snapshot of UI state)
 * View   → Intent (user actions / events)
 * Intent → processed by Store, emits new State + side Effects
 */

/** Marker interface for all UI states */
interface MVIState

/** Marker interface for all user intents / events */
interface MVIIntent

/** Marker interface for one-shot side effects (navigation, toasts, etc.) */
interface MVIEffect

/**
 * Core MVI Store contract.
 * Each screen has one Store that holds [state], accepts [intent]s,
 * and emits [effect]s for one-shot side effects.
 */
interface MVIStore<S : MVIState, I : MVIIntent, E : MVIEffect> {
    val state: StateFlow<S>
    val effect: Flow<E>
    fun dispatch(intent: I)
}
