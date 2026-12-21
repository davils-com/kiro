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

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal
import java.net.StandardProtocolFamily
import java.net.UnixDomainSocketAddress
import java.nio.channels.ClosedChannelException
import java.nio.channels.ServerSocketChannel

internal class ChannelListener(path: String) : DbusListener {
    private val server: ServerSocketChannel = ServerSocketChannel.open(StandardProtocolFamily.UNIX)

    init {
        val bound = runCatching { server.bind(UnixDomainSocketAddress.of(path)) }
        bound.onFailure { server.close() }
        val _ = bound.getOrThrow()
    }

    override fun accept(): DbusTransport? {
        if (!server.isOpen) return null
        val accepted = runCatching { server.accept() }
        val failure = accepted.exceptionOrNull()
        if (failure != null && failure !is ClosedChannelException) throw failure
        return accepted.getOrNull()?.let(::ChannelTransport)
    }

    override fun close() {
        server.close()
    }
}
