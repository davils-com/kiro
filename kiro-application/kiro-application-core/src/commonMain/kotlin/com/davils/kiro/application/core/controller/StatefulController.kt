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

import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * A [Controller] with something to show: it holds the state, and only it changes the state.
 *
 * ```kotlin
 * class ServerController(private val watchServer: WatchServer, private val restartServer: RestartServer) :
 *     StatefulController<ServerState>(initial = ServerState(server = watchServer().current())) {
 *     override suspend fun onStart() {
 *         observe(watchServer().changes) { state, server -> state.copy(server = server) }
 *     }
 *
 *     fun restart() {
 *         launch {
 *             val isRestarted = restartServer()
 *             update { state -> state.copy(isFailed = !isRestarted) }
 *         }
 *     }
 * }
 * ```
 *
 * Every change happens in one step, so two that come at the same time never lose one of them. The function that makes
 * the next state must be pure, because it runs again when another thread was faster.
 *
 * Thread-safe, as far as a subclass adds nothing that is not.
 *
 * @param S the class of the state.
 * @param initial the state at first.
 * @constructor Creates a controller that shows [initial] and was not started yet.
 * @since 1.0.0
 */
public open class StatefulController<S : ControllerState> protected constructor(private val initial: S) :
    Controller() {
    private val states: MutableStateFlow<S> = MutableStateFlow(initial)

    /**
     * The state that is shown now, and every later one.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<S> = states.asStateFlow()

    /**
     * Replaces the state with the one [change] makes from it.
     *
     * @param change returns the next state.
     * @since 1.0.0
     */
    protected fun update(change: (state: S) -> S) {
        states.update(change)
    }

    /**
     * Replaces the state with the one [change] makes from it, if [condition] holds for that same state.
     *
     * The two belong together: no other change comes between the question and the answer, so a second click while
     * something is running never starts it twice.
     *
     * @param condition returns whether the state may change.
     * @param change returns the next state.
     * @return whether [condition] held.
     * @since 1.0.0
     */
    protected fun updateIf(condition: (state: S) -> Boolean, change: (state: S) -> S): Boolean {
        while (true) {
            val current = states.value
            if (!condition(current)) return false
            if (states.compareAndSet(expect = current, update = change(current))) return true
        }
    }

    /**
     * Shows the state again that the controller was created with.
     *
     * @since 1.0.0
     */
    protected fun reset() {
        states.value = initial
    }

    /**
     * Takes every value of [values] into the state until the controller is stopped, beside everything else it does.
     *
     * A value that is there at once, such as that of a [StateFlow], is part of the state when this function returns.
     *
     * @param T the type of the values.
     * @param values the values to follow.
     * @param change returns the next state with a value in it.
     * @return the work, for a caller that takes it back.
     * @throws IllegalStateException if the controller was not started yet, such as in its constructor.
     * @since 1.0.0
     */
    @IgnorableReturnValue
    protected fun <T> observe(values: Flow<T>, change: (state: S, value: T) -> S): Job = launch {
        values.collect { value -> update { state -> change(state, value) } }
    }
}
