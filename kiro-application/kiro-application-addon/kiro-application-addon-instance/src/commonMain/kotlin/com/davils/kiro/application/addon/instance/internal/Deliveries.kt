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

import com.davils.kiro.application.core.activation.Activation
import com.davils.kiro.application.core.activation.ActivationResult
import com.davils.kiro.application.core.activation.Activations
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import com.davils.kiro.application.core.activation.Limits as ActivationLimits

private const val MAX_REMEMBERED: Int = 64

private val ANSWER_GRACE: Duration = 250.milliseconds

internal class Deliveries(private val activations: Activations, private val telemetry: InstanceTelemetry) {
    private val queue: Channel<Delivery> = Channel(capacity = ActivationLimits.MAX_PENDING)
    private val requests: Requests = Requests(MAX_REMEMBERED)

    suspend fun run() {
        try {
            for (delivery in queue) delivered(delivery)
        } finally {
            val left = generateSequence { queue.tryReceive().getOrNull() }.count()
            telemetry.lost(left)
        }
    }

    suspend fun isTaken(requestId: ByteString, activation: Activation, count: Int): Boolean {
        if (!requests.isFirst(requestId)) return true
        val isTaken = isQueued(Delivery(activation = activation, count = count))
        if (!isTaken) requests.forget(requestId)
        return isTaken
    }

    fun close() {
        val _ = queue.close()
    }

    private suspend fun isQueued(delivery: Delivery): Boolean {
        if (!queue.trySend(delivery).isSuccess) return false
        val told = withTimeoutOrNull(ANSWER_GRACE) { delivery.answer.await() }
        val _ = delivery.answer.complete(ActivationResult.Held)
        val result = told ?: delivery.answer.await()
        return result != ActivationResult.Refused
    }

    private suspend fun delivered(delivery: Delivery) {
        val result = activations.activate(delivery.activation)
        val isTold = delivery.answer.complete(result)
        val isRefused = result == ActivationResult.Refused
        if (!isRefused) telemetry.forwarded(delivery.count, result)
        if (isRefused && !isTold) telemetry.lost(count = 1)
    }
}
