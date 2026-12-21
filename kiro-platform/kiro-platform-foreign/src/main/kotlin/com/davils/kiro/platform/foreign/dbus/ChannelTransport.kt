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
import java.nio.ByteBuffer
import java.nio.channels.SocketChannel

/**
 * A [DbusTransport] over a [SocketChannel] of the JDK, which carries no descriptors.
 *
 * @param channel the connected channel, which the transport owns.
 * @constructor Takes the channel.
 * @since 1.0.0
 */
@DavilsInternal
public class ChannelTransport(private val channel: SocketChannel) : DbusTransport {
    override val isPassingFds: Boolean = false

    override fun write(bytes: ByteArray, fds: List<UnixFd>) {
        if (fds.isNotEmpty()) throw DbusException("The socket of the JDK cannot pass descriptors")
        val buffer = ByteBuffer.wrap(bytes)
        while (buffer.hasRemaining()) channel.write(buffer)
    }

    override fun read(count: Int): ByteArray {
        val buffer = ByteBuffer.allocate(count)
        while (buffer.hasRemaining()) {
            if (channel.read(buffer) < 0) throw DbusException("The bus closed the connection")
        }
        return buffer.array()
    }

    override fun takeFds(count: Int): List<UnixFd> {
        if (count > 0) throw DbusException("The socket of the JDK cannot receive descriptors")
        return emptyList()
    }

    override fun close() {
        channel.close()
    }

    /**
     * Shows whether the channel is open.
     *
     * @return the transport as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ChannelTransport(isOpen=${channel.isOpen})"
}
