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

package com.davils.kiro.application.addon.instance.fixture

import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.addon.instance.internal.Arrival
import com.davils.kiro.application.addon.instance.internal.Link
import com.davils.kiro.application.addon.instance.internal.Listener
import kotlinx.coroutines.channels.Channel
import kotlinx.io.bytestring.ByteString

internal class MemoryListener(private val frameBytes: Int, private val onClose: () -> Unit) : Listener {
    private val arrivals: Channel<Arrival> = Channel(Channel.UNLIMITED)

    fun connect(): Link {
        val toServer = Channel<ByteString>(capacity = BUFFER)
        val toClient = Channel<ByteString>(capacity = BUFFER)
        val server = MemoryLink(incoming = toServer, outgoing = toClient, frameBytes = frameBytes, peerProcess = CLIENT)
        val _ = arrivals.trySend(Arrival.Connected(server))
        return MemoryLink(
            incoming = toClient,
            outgoing = toServer,
            frameBytes = Limits.MAX_FRAME_BYTES,
            peerProcess = SERVER,
        )
    }

    fun inject(arrival: Arrival) {
        val _ = arrivals.trySend(arrival)
    }

    override suspend fun accept(): Arrival = arrivals.receiveCatching().getOrNull() ?: Arrival.Closed

    override fun close() {
        val _ = arrivals.close()
        onClose()
    }

    companion object {
        const val SERVER: Long = 4_242

        const val CLIENT: Long = 4_343

        private const val BUFFER: Int = 16
    }
}
