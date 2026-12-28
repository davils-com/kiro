/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.application.core.controller

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * What stands behind something on screen, such as a page, a window or the splash screen: it holds the state that is
 * shown and offers what the user can do as functions.
 *
 * The state is read from [state] and changes only inside the controller, through [update]. A controller gets everything
 * it needs through its constructor, the scope it works in among it, and knows nothing of the user interface:
 *
 * ```kotlin
 * class ServerController(private val servers: Servers, private val scope: CoroutineScope) :
 *     Controller<ServerState>(initial = ServerState(isRestarting = false)) {
 *     fun restart() {
 *         update { state -> state.copy(isRestarting = true) }
 *         scope.launch { servers.restart() }
 *     }
 * }
 * ```
 *
 * Only a subclass can be created, so that the actions have a place and a name.
 *
 * Thread-safe, as far as a subclass adds nothing that is not.
 *
 * @param S the class of the state, an immutable value with `equals`; [Unit] for a controller that only acts.
 * @param initial the state at first.
 * @since 1.0.0
 */
public open class Controller<S : Any> protected constructor(initial: S) {
    private val states: MutableStateFlow<S> = MutableStateFlow(initial)

    /**
     * The state that is shown now, and every later one.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<S> = states.asStateFlow()

    /**
     * Replaces the state with the one [change] makes from it, in one step.
     *
     * @param change returns the next state; it must be pure, because it runs again when another thread was faster.
     * @since 1.0.0
     */
    protected fun update(change: (state: S) -> S) {
        states.update(change)
    }
}
