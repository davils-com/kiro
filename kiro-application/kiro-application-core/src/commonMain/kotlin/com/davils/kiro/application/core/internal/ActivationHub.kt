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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.core.internal

import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.core.activation.Activation
import com.davils.kiro.application.core.activation.ActivationHandler
import com.davils.kiro.application.core.activation.ActivationResult
import com.davils.kiro.application.core.activation.Activations
import com.davils.kiro.application.core.activation.Limits
import com.davils.kiro.application.core.patience.Patience
import com.davils.knot.failure.FailureHandler
import com.davils.knot.failure.FailureOrigin
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

private val ACTIVATION: FailureOrigin = FailureOrigin.Component(kind = "application", name = "activation")

internal class ActivationHub(override val launch: Activation) : Activations {
    private val delivery = Mutex()
    private val guard = Mutex()
    private val patience: MutableMap<ActivationHandler, Patience> = mutableMapOf()
    private val pending = ArrayDeque<Activation>()
    private var handlers: Extensions<ActivationHandler>? = null
    private var failures: FailureHandler? = null
    private var scope: CoroutineScope? = null
    private var follower: Job? = null
    private var isClosed: Boolean = false

    suspend fun open(handlers: Extensions<ActivationHandler>, failures: FailureHandler, scope: CoroutineScope) {
        delivery.withLock {
            this.handlers = handlers
            this.failures = failures
            this.scope = scope
            follower = scope.launch { handlers.values.collect { found -> if (found.isNotEmpty()) flush() } }
        }
    }

    suspend fun close() {
        delivery.withLock {
            follower?.cancel()
            guard.withLock {
                isClosed = true
                pending.clear()
            }
        }
    }

    override suspend fun activate(activation: Activation): ActivationResult {
        val isNested = currentCoroutineContext()[Handing]?.hub === this
        if (!isNested) return delivery.withLock { delivered(activation) }
        val result = held(activation)
        val _ = scope?.launch { flush() }
        return result
    }

    private suspend fun delivered(activation: Activation): ActivationResult {
        val found = handlers?.run { values.value }.orEmpty()
        if (isClosed || found.isEmpty()) return held(activation)
        val taken = found.map { handler -> isTaken(handler.value, activation) }
        return ActivationResult.Delivered.takeIf { true in taken } ?: ActivationResult.Refused
    }

    private suspend fun flush() {
        do {
            val isHanded = delivery.withLock { isNextHanded() }
        } while (isHanded)
    }

    private suspend fun isNextHanded(): Boolean {
        val found = handlers?.run { values.value }.orEmpty()
        val next = guard.withLock { pending.takeIf { found.isNotEmpty() }?.removeFirstOrNull() } ?: return false
        found.forEach { handler -> val _ = isTaken(handler.value, next) }
        return true
    }

    private suspend fun held(activation: Activation): ActivationResult = guard.withLock {
        val isRefused = isClosed || pending.size >= Limits.MAX_PENDING
        if (!isRefused) pending.addLast(activation)
        ActivationResult.Refused.takeIf { isRefused } ?: ActivationResult.Held
    }

    private suspend fun isTaken(handler: ActivationHandler, activation: Activation): Boolean {
        val waiting = patience.getOrPut(handler) { Patience() }
        val answer = waiting.wait(Limits.HANDLER_TIMEOUT) {
            withContext(Handing(this)) { handler.handle(activation) }
        }
        val late = IllegalStateException("A handler of activations did not return in time").takeIf { answer == null }
        val failure = late ?: answer?.exceptionOrNull()
        failure?.let { found -> failures?.submit(found, ACTIVATION) }
        return failure == null
    }

    private class Handing(val hub: ActivationHub) : AbstractCoroutineContextElement(Handing) {
        companion object : CoroutineContext.Key<Handing>
    }
}
