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

import com.davils.kiro.application.addon.instance.Limits
import kotlinx.coroutines.channels.Channel
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

internal class BroadcastListener(private val frameBytes: Int) : Listener {
    private val arrivals: Channel<Arrival> = Channel(capacity = Limits.MAX_CONNECTIONS)
    private val links: MutableMap<String, Channel<Received>> = mutableMapOf()
    private var channel: JsAny? = null

    fun attach(opened: JsAny) {
        channel = opened
    }

    fun received(message: String) {
        val opened = channel ?: return
        val connection = Broadcasts.connectionOf(message, Broadcasts.TO_LEADER)
        val parsed = connection?.let { found -> Broadcasts.parse(message, Broadcasts.TO_LEADER, found, frameBytes) }
        if (connection != null && parsed != null) passed(opened, connection, parsed)
    }

    override suspend fun accept(): Arrival = arrivals.receiveCatching().getOrNull() ?: Arrival.Closed

    override fun close() {
        val opened = channel
        channel = null
        val _ = arrivals.close()
        links.values.forEach { incoming -> val _ = incoming.close() }
        links.clear()
        opened?.let(Broadcasts::close)
    }

    override fun toString(): String = "BroadcastListener(links=${links.size})"

    private fun passed(opened: JsAny, connection: String, received: Received) {
        val known = links[connection]
        val isEnd = received == Received.Closed
        val incoming = known ?: admitted(opened, connection).takeUnless { _ -> isEnd }
        if (isEnd) {
            val _ = known?.close()
        }
        if (!isEnd) {
            val _ = incoming?.trySend(received)
        }
        if (!isEnd && incoming == null) Broadcasts.end(opened, Broadcasts.TO_FOLLOWER, connection)
    }

    private fun admitted(opened: JsAny, connection: String): Channel<Received>? {
        if (links.size >= Limits.MAX_CONNECTIONS) return null
        val incoming = Channel<Received>(capacity = Broadcasts.QUEUE)
        val link = BroadcastLink(
            channel = opened,
            connection = connection,
            direction = Broadcasts.TO_FOLLOWER,
            incoming = incoming,
            onClose = { val _ = links.remove(connection) },
        )
        val isAccepted = arrivals.trySend(Arrival.Connected(link)).isSuccess
        if (isAccepted) links[connection] = incoming
        return incoming.takeIf { _ -> isAccepted }
    }
}
