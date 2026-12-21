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

import com.davils.katalog.files.FilePath
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import java.net.UnixDomainSocketAddress
import java.nio.channels.SocketChannel

/**
 * The ways to the socket of a bus.
 *
 * @since 1.0.0
 */
@DavilsInternal
public object DbusConnectors {
    /**
     * Through a [SocketChannel] of the JDK, without descriptors.
     *
     * @since 1.0.0
     */
    public val channel: DbusConnector = DbusConnector(::channelOf)

    private fun channelOf(path: FilePath): DbusTransport =
        ChannelTransport(SocketChannel.open(UnixDomainSocketAddress.of(path.toString())))

    /**
     * Through a socket of the C library that passes descriptors, as logind needs for `Inhibit`.
     *
     * @param isNativeAllowed whether native code may run, [Foreign.isAllowed] unless a test of the real system says so.
     * @return the connector, or `null` if native access is not allowed or the system is neither Linux nor macOS.
     * @since 1.0.0
     */
    public fun descriptors(isNativeAllowed: Boolean = Foreign.isAllowed): DbusConnector? =
        DbusConnector(FdTransport::connect).takeIf { isNativeAllowed && PosixSockets.layout != null }
}
