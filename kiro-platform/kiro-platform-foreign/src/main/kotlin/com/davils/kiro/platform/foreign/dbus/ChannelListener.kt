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
import java.nio.channels.ClosedSelectorException
import java.nio.channels.SelectionKey
import java.nio.channels.Selector
import java.nio.channels.ServerSocketChannel
import java.nio.channels.SocketChannel

internal class ChannelListener(path: String) : DbusListener {
    private val server: ServerSocketChannel = ServerSocketChannel.open(StandardProtocolFamily.UNIX)

    private val selector: Selector = Selector.open()

    init {
        val bound = runCatching {
            server.bind(UnixDomainSocketAddress.of(path))
            server.configureBlocking(false)
            server.register(selector, SelectionKey.OP_ACCEPT)
        }
        bound.onFailure { close() }
        val _ = bound.getOrThrow()
    }

    override fun accept(): DbusTransport? {
        val accepted = runCatching {
            var found: SocketChannel? = null
            while (found == null && server.isOpen) {
                val _ = selector.select()
                selector.selectedKeys().clear()
                found = server.accept()
            }
            found
        }
        val failure = accepted.exceptionOrNull()
        val isClosed = failure is ClosedChannelException || failure is ClosedSelectorException
        if (failure != null && !isClosed) throw failure
        return accepted.getOrNull()?.let(::ChannelTransport)
    }

    override fun close() {
        server.close()
        selector.close()
    }
}
