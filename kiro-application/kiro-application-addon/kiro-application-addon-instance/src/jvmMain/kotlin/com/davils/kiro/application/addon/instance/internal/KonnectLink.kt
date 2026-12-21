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

import com.davils.konnect.ipc.core.connection.IpcWriteResult
import com.davils.konnect.ipc.core.framing.IpcFrameResult
import com.davils.konnect.ipc.core.framing.IpcFramedConnection
import kotlinx.io.bytestring.ByteString

internal class KonnectLink(private val connection: IpcFramedConnection<ByteString>) : Link {
    override val peerProcess: Long? get() = connection.peer.processId

    override suspend fun receive(): Received = when (val result = connection.receive()) {
        is IpcFrameResult.Received -> Received.Frame(result.frame)
        is IpcFrameResult.TooLarge -> Received.TooLarge
        is IpcFrameResult.Failed, IpcFrameResult.Closed -> Received.Closed
    }

    override suspend fun send(frame: ByteString): Boolean = connection.send(frame) == IpcWriteResult.Written

    override fun close() {
        connection.close()
    }

    override fun toString(): String = "KonnectLink(open=${connection.isOpen})"
}
