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

import com.davils.kiro.application.addon.instance.Limits
import com.davils.konnect.ipc.client.IpcClient
import com.davils.konnect.ipc.client.IpcConnectResult
import com.davils.konnect.ipc.client.ipcClient
import com.davils.konnect.ipc.core.access.IpcAccess
import com.davils.konnect.ipc.core.address.IpcAddress
import com.davils.konnect.ipc.core.address.IpcName
import com.davils.konnect.ipc.core.address.IpcScope
import com.davils.konnect.ipc.core.framing.IpcFraming
import com.davils.konnect.ipc.server.IpcServer
import com.davils.konnect.ipc.server.ipcServer
import com.davils.konnect.ipc.server.outcome.IpcBindResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.time.Duration

internal class KonnectCourier(private val dispatcher: CoroutineDispatcher) : Courier {
    override suspend fun listen(name: String, frameBytes: Int): Listener? {
        val server = addressOf(name)?.let { address -> serverOf(address) }
        val isBound = server?.bind() == IpcBindResult.Bound
        if (!isBound) server?.close()
        val framing = IpcFraming.lengthPrefixed(frameBytes)
        return server?.takeIf { _ -> isBound }?.let { bound -> KonnectListener(server = bound, framing = framing) }
    }

    override suspend fun connect(name: String, timeout: Duration): Link? {
        val client = addressOf(name)?.let { address -> clientOf(address, timeout) }
        val connected = client?.connect() as? IpcConnectResult.Connected
        val framing = IpcFraming.lengthPrefixed(Limits.MAX_FRAME_BYTES)
        return connected?.let { found -> KonnectLink(found.connection.framed(framing)) }
    }

    override fun toString(): String = "KonnectCourier"

    private fun serverOf(address: IpcAddress): IpcServer = ipcServer(dispatcher) {
        this.address = address
        access = IpcAccess.CURRENT_USER
        maxConnections = Limits.MAX_CONNECTIONS
    }

    private fun clientOf(address: IpcAddress, timeout: Duration): IpcClient = ipcClient(dispatcher) {
        this.address = address
        trust = IpcAccess.CURRENT_USER
        connectTimeout = timeout
    }

    private fun addressOf(name: String): IpcAddress? {
        val parsed = IpcName.parseOrNull(name) ?: return null
        return IpcAddress.Named(name = parsed, scope = IpcScope.User)
    }
}
