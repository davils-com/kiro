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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.application.addon.instance.internal

import kotlinx.coroutines.channels.Channel
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.time.Duration

internal class BroadcastCourier : Courier {
    override suspend fun listen(name: String, frameBytes: Int): Listener? {
        val listener = BroadcastListener(frameBytes)
        val channel = opened(name) { message -> listener.received(message) } ?: return null
        listener.attach(channel)
        return listener
    }

    override suspend fun connect(name: String, timeout: Duration): Link? {
        val connection = Broadcasts.connectionId()
        val incoming = Channel<Received>(capacity = Broadcasts.QUEUE)
        val channel = opened(name) { message ->
            val parsed = Broadcasts.parse(message, Broadcasts.TO_FOLLOWER, connection, Broadcasts.MAX_ANSWER_BYTES)
            parsed?.let { received -> val _ = incoming.trySend(received) }
        } ?: return null
        return BroadcastLink(
            channel = channel,
            connection = connection,
            direction = Broadcasts.TO_LEADER,
            incoming = incoming,
            onClose = { Broadcasts.close(channel) },
        )
    }

    override fun toString(): String = "BroadcastCourier"

    private fun opened(name: String, listener: (String) -> Unit): JsAny? = Broadcasts.open(name, listener)
}
