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

/**
 * The way the bytes of the bus, and the descriptors that come with them, travel over a socket of Unix. One thread
 * reads and one thread writes at a time; [close] ends both and closes every descriptor nobody took.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface DbusTransport : AutoCloseable {
    /**
     * Whether descriptors can travel, which the JDK cannot do.
     *
     * @since 1.0.0
     */
    public val isPassingFds: Boolean

    /**
     * Writes all bytes, and the descriptors with the first of them.
     *
     * @param bytes the bytes.
     * @param fds the descriptors; the caller still owns them afterwards.
     * @throws DbusException if the socket closed or descriptors cannot travel.
     * @since 1.0.0
     */
    public fun write(bytes: ByteArray, fds: List<UnixFd> = emptyList())

    /**
     * Reads exactly [count] bytes and keeps the descriptors that came with them.
     *
     * @param count how many bytes.
     * @return the bytes.
     * @throws DbusException if the socket closed or too many descriptors arrived.
     * @since 1.0.0
     */
    public fun read(count: Int): ByteArray

    /**
     * Takes the oldest descriptors that arrived, whose ownership passes to the caller.
     *
     * @param count how many.
     * @return the descriptors.
     * @throws DbusException if fewer arrived.
     * @since 1.0.0
     */
    public fun takeFds(count: Int): List<UnixFd>

    /**
     * Closes the socket and every descriptor nobody took.
     *
     * @since 1.0.0
     */
    override fun close()
}
