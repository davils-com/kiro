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

import com.davils.kiro.application.addon.instance.internal.Link
import com.davils.kiro.application.addon.instance.internal.Received
import kotlinx.coroutines.channels.Channel
import kotlinx.io.bytestring.ByteString

internal class MemoryLink(
    private val incoming: Channel<ByteString>,
    private val outgoing: Channel<ByteString>,
    private val frameBytes: Int,
    override val peerProcess: Long?,
) : Link {
    override suspend fun receive(): Received {
        val frame = incoming.receiveCatching().getOrNull() ?: return Received.Closed
        val isTooLarge = frame.size > frameBytes
        if (isTooLarge) close()
        return Received.TooLarge.takeIf { _ -> isTooLarge } ?: Received.Frame(frame)
    }

    override suspend fun send(frame: ByteString): Boolean = outgoing.trySend(frame).isSuccess

    override fun close() {
        incoming.cancel()
        val _ = outgoing.close()
    }
}
