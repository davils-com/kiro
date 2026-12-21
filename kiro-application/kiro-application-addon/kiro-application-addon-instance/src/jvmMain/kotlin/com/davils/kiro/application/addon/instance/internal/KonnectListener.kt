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

import com.davils.konnect.ipc.core.framing.IpcFraming
import com.davils.konnect.ipc.server.IpcServer
import com.davils.konnect.ipc.server.outcome.IpcAcceptResult
import kotlinx.io.bytestring.ByteString

internal class KonnectListener(private val server: IpcServer, private val framing: IpcFraming<ByteString>) : Listener {
    override suspend fun accept(): Arrival = when (val result = server.accept()) {
        is IpcAcceptResult.Accepted -> Arrival.Connected(KonnectLink(result.connection.framed(framing)))
        is IpcAcceptResult.PeerRejected -> Arrival.Foreign
        is IpcAcceptResult.Failed -> Arrival.Failed
        IpcAcceptResult.NotListening -> Arrival.Closed
    }

    override fun close() {
        server.close()
    }

    override fun toString(): String = "KonnectListener($server)"
}
