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

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

/**
 * Starts and stops a [Controller], for the one who shows it and owns its life.
 *
 * [NoController] stands behind many pages at once and is therefore neither started nor stopped.
 *
 * Thread-safe.
 *
 * @param controller the controller, which nobody started before.
 * @param scope the scope the controller works in; its work ends with it at the latest.
 * @param onFailure hears of every failure of the start and of launched work.
 * @constructor Starts nothing yet.
 * @since 1.0.0
 */
@DavilsInternal
public class ControllerLifetime(
    private val controller: Controller,
    scope: CoroutineScope,
    onFailure: (cause: Throwable) -> Unit,
) {
    private val work: ControllerWork = ControllerWork(parent = scope, onFailure = onFailure)
    private val beginning: Job = work.child()
    private val begun: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val ended: MutableStateFlow<Boolean> = MutableStateFlow(false)

    /**
     * Starts the controller and returns at its first suspension.
     *
     * @throws IllegalStateException if the controller was started before.
     * @since 1.0.0
     */
    public fun start() {
        if (controller === NoController) return
        controller.attach(work)
        begun.value = true
        val _ = work.launch(context = beginning + Beginning(this)) { begin() }
    }

    /**
     * Ends the start if it still runs, lets the controller finish, and cancels everything it launched. A controller
     * that was not started through this lifetime stays as it is, and a second call does nothing.
     *
     * The caller bounds the time, because the controller is foreign code: when this call is cancelled, the work of the
     * controller is cancelled all the same.
     *
     * @throws Throwable what `onStop` of the controller threw.
     * @since 1.0.0
     */
    public suspend fun stop() {
        val isDue = begun.value && !ended.getAndUpdate { true }
        if (!isDue) return
        try {
            val isInside = currentCoroutineContext()[Beginning]?.lifetime === this
            if (!isInside) beginning.cancelAndJoin()
            controller.runStop()
        } finally {
            controller.markStopped()
            work.cancel()
        }
    }

    /**
     * Shows where the controller is in its life, and nothing of the controller.
     *
     * @return the lifetime as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ControllerLifetime(${controller.lifecycle.value})"

    private suspend fun begin() {
        val result = attempted { controller.runStart() }
        val reached = ControllerLifecycle.Started.takeIf { result.isSuccess } ?: ControllerLifecycle.Failed
        controller.move(from = ControllerLifecycle.Starting, to = reached)
        result.getOrThrow()
    }

    private class Beginning(val lifetime: ControllerLifetime) : AbstractCoroutineContextElement(Beginning) {
        companion object Key : CoroutineContext.Key<Beginning>
    }
}
