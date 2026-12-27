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

package com.davils.kiro.application.addon.instance.internal

import com.davils.knot.shutdown.Shutdown
import com.davils.knot.shutdown.ShutdownState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.selects.select

internal class Readiness(private val shutdown: Shutdown) {
    private val running: CompletableDeferred<Unit> = CompletableDeferred()

    val isEnding: Boolean get() = shutdown.isStarted

    fun running() {
        val _ = running.complete(Unit)
    }

    suspend fun awaitEnding() {
        val _ = shutdown.state.first { state -> state != ShutdownState.Running }
    }

    suspend fun isReached(scope: CoroutineScope, link: Link): Boolean {
        if (running.isCompleted) return !isEnding
        val left = scope.async { link.receive() }
        val isRunning = select {
            left.onAwait { _ -> false }
            running.onAwait { _ -> true }
        }
        return isRunning && !isEnding
    }
}
