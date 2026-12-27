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
import kotlinx.io.bytestring.ByteString
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

internal class BroadcastLink(
    private val channel: JsAny,
    private val connection: String,
    private val direction: String,
    private val incoming: Channel<Received>,
    private val onClose: () -> Unit,
) : Link {
    private var isOpen: Boolean = true

    override val peerProcess: Long? get() = null

    override suspend fun receive(): Received {
        if (!isOpen) return Received.Closed
        return incoming.receiveCatching().getOrNull() ?: Received.Closed
    }

    override suspend fun send(frame: ByteString): Boolean {
        if (!isOpen) return false
        Broadcasts.post(channel, direction, connection, frame)
        return true
    }

    override fun close() {
        if (!isOpen) return
        isOpen = false
        val _ = incoming.close()
        Broadcasts.end(channel, direction, connection)
        onClose()
    }

    override fun toString(): String = "BroadcastLink(open=$isOpen)"
}
