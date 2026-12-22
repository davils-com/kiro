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

package com.davils.kiro.application.core.internal

import com.davils.kaddon.core.extension.Extension
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.core.activation.Activation
import com.davils.kiro.application.core.activation.ActivationHandler
import com.davils.kiro.application.core.activation.ActivationResult
import com.davils.kiro.application.core.activation.Activations
import com.davils.kiro.application.core.activation.Limits
import com.davils.knot.failure.FailureHandler
import com.davils.knot.failure.FailureOrigin
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

private val ACTIVATION: FailureOrigin = FailureOrigin.Component(kind = "application", name = "activation")

internal class ActivationHub(override val launch: Activation) : Activations {
    private val delivery = Mutex()
    private val pending = ArrayDeque<Activation>()
    private var handlers: Extensions<ActivationHandler>? = null
    private var failures: FailureHandler? = null
    private var follower: Job? = null
    private var isClosed: Boolean = false

    suspend fun open(handlers: Extensions<ActivationHandler>, failures: FailureHandler, scope: CoroutineScope) {
        delivery.withLock {
            this.handlers = handlers
            this.failures = failures
            follower = scope.launch { handlers.values.collect { found -> if (found.isNotEmpty()) flush() } }
        }
    }

    suspend fun close() {
        delivery.withLock {
            isClosed = true
            pending.clear()
            follower?.cancel()
        }
    }

    override suspend fun activate(activation: Activation): ActivationResult = delivery.withLock {
        val found = handlers?.run { values.value }.orEmpty()
        if (isClosed || found.isEmpty()) return@withLock held(activation)
        found.forEach { handler -> handed(handler, activation) }
        ActivationResult.Delivered
    }

    private suspend fun flush() {
        delivery.withLock {
            val found = handlers?.run { values.value }.orEmpty()
            while (found.isNotEmpty() && pending.isNotEmpty()) {
                val next = pending.removeFirst()
                found.forEach { handler -> handed(handler, next) }
            }
        }
    }

    private fun held(activation: Activation): ActivationResult {
        val isRefused = isClosed || pending.size >= Limits.MAX_PENDING
        if (isRefused) return ActivationResult.Refused
        pending.addLast(activation)
        return ActivationResult.Held
    }

    private suspend fun handed(handler: Extension<ActivationHandler>, activation: Activation) {
        val result = attempted {
            val handled = withTimeoutOrNull(Limits.HANDLER_TIMEOUT) { handler.value.handle(activation) }
            checkNotNull(handled) { "A handler of activations did not return in time" }
        }
        result.onFailure { failure -> failures?.submit(failure, ACTIVATION) }
    }
}
