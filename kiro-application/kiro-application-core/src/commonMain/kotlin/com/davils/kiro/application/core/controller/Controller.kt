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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val NOT_STARTED: String =
    "A controller works only once it was started. Move this call out of its constructor and into onStart"

private const val REUSED: String = "A controller lives once. Create a new one instead of handing out one that was used"

/**
 * What stands behind something on screen, such as a page, a window or the splash screen, and offers what the user can
 * do as functions. A controller with something to show is a [StatefulController].
 *
 * A controller gets what it works with through its constructor and nothing else: no scope, and nothing of the user
 * interface. Whoever shows it starts it once before it is shown and stops it once afterwards, so its whole life is
 * described by two functions:
 *
 * ```kotlin
 * class PlayerController(private val player: Player) : Controller() {
 *     override suspend fun onStart() {
 *         player.open()
 *     }
 *
 *     override suspend fun onStop() {
 *         player.close()
 *     }
 *
 *     fun play() {
 *         launch { player.play() }
 *     }
 * }
 * ```
 *
 * - **Nothing runs before the start.** A constructor and an `init` block only keep values; [launch] fails there.
 * - **The start holds nobody up.** What is shown appears at once, also while [onStart] still waits for something.
 * - **The stop is complete.** [onStop] runs to its end, within the time the one who shows the controller gives it, and
 *   only then is everything the controller launched cancelled.
 * - **No failure is silent and none spreads.** What [onStart], [onStop] or launched work throws is reported to the
 *   application, and the other work of the controller goes on.
 *
 * Thread-safe, as far as a subclass adds nothing that is not.
 *
 * @constructor Creates a controller that was not started yet.
 * @since 1.0.0
 */
public open class Controller protected constructor() {
    private val stages: MutableStateFlow<ControllerLifecycle> = MutableStateFlow(ControllerLifecycle.Created)
    private val work: MutableStateFlow<ControllerWork?> = MutableStateFlow(null)

    /**
     * Where the controller is in its life now, and every later step of it.
     *
     * @since 1.0.0
     */
    public val lifecycle: StateFlow<ControllerLifecycle> = stages.asStateFlow()

    /**
     * Begins the work of the controller, such as watching the values it shows; it does nothing by default.
     *
     * It is called exactly once. The part before its first suspension runs before the controller is shown, so a value
     * that is there at once is never missing on the first frame.
     *
     * @since 1.0.0
     */
    protected open suspend fun onStart() {}

    /**
     * Ends the work of the controller, such as saving or closing what [onStart] opened; it does nothing by default.
     *
     * It is called exactly once for a controller whose start began, also when that start failed or was still waiting,
     * which is cancelled first. Launched work still runs meanwhile and is cancelled afterwards.
     *
     * @since 1.0.0
     */
    protected open suspend fun onStop() {}

    /**
     * Runs [block] beside everything else the controller does, until it ends or the controller was stopped.
     *
     * [block] begins at once, in the call of this function, and goes on in the context of the one who shows the
     * controller. A failure of it is reported and ends nothing else. After the stop nothing runs any more, so a click
     * that comes too late does nothing.
     *
     * @param block the work.
     * @return the work, for a caller that waits for it or takes it back.
     * @throws IllegalStateException if the controller was not started yet, such as in its constructor.
     * @since 1.0.0
     */
    @IgnorableReturnValue
    protected fun launch(block: suspend () -> Unit): Job {
        val current = checkNotNull(work.value) { NOT_STARTED }
        return current.launch(block = block)
    }

    internal fun attach(work: ControllerWork) {
        val isFirst = this.work.compareAndSet(expect = null, update = work)
        check(isFirst) { REUSED }
        stages.value = ControllerLifecycle.Starting
    }

    internal fun move(from: ControllerLifecycle, to: ControllerLifecycle) {
        val _ = stages.compareAndSet(expect = from, update = to)
    }

    internal fun markStopped() {
        stages.value = ControllerLifecycle.Stopped
    }

    internal suspend fun runStart() {
        onStart()
    }

    internal suspend fun runStop() {
        onStop()
    }
}
