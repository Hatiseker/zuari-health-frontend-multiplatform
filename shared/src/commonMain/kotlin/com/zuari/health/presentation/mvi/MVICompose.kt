package com.zuari.health.presentation.mvi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.flow.Flow

/**
 * Composable helper to collect state and handle one-shot effects.
 *
 * Usage:
 * ```
 * @Composable
 * fun HomeScreen() {
 *     val screenModel = koinScreenModel<HomeScreenModel>()
 *     MVICompose(
 *         store = screenModel,
 *         onEffect = { effect ->
 *             when (effect) {
 *                 is HomeEffect.NavigateToDetail -> navigator.push(DetailScreen(effect.id))
 *             }
 *         }
 *     ) { state ->
 *         HomeContent(state = state, onIntent = screenModel::dispatch)
 *     }
 * }
 * ```
 */
@Composable
fun <S : MVIState, I : MVIIntent, E : MVIEffect> MVICompose(
    store: MVIStore<S, I, E>,
    onEffect: suspend (E) -> Unit = {},
    content: @Composable (state: S) -> Unit
) {
    val state by store.state.collectAsState()

    CollectEffect(flow = store.effect, onEffect = onEffect)

    content(state)
}

@Composable
fun <E> CollectEffect(
    flow: Flow<E>,
    onEffect: suspend (E) -> Unit
) {
    LaunchedEffect(flow) {
        flow.collect { effect ->
            onEffect(effect)
        }
    }
}
