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
import com.davils.katalog.files.PathStyle
import com.davils.kore.core.annotation.DavilsInternal

private const val ADDRESS: String = "DBUS_SESSION_BUS_ADDRESS"

private const val RUNTIME: String = "XDG_RUNTIME_DIR"

private const val SYSTEM: String = "DBUS_SYSTEM_BUS_ADDRESS"

private const val SYSTEM_SOCKET: String = "/run/dbus/system_bus_socket"

private const val TRANSPORT: String = "unix:"

private const val PATH: String = "path="

private const val HEX: Int = 16

private const val ESCAPE_LENGTH: Int = 2

/**
 * Finds the socket of the session bus or of the system bus.
 *
 * @since 1.0.0
 */
@DavilsInternal
public object DbusAddress {
    /**
     * Reads the address from `DBUS_SESSION_BUS_ADDRESS`, or takes the default below `XDG_RUNTIME_DIR` when none is set.
     *
     * @param environment the variables of the environment.
     * @return the path of the socket, or `null` if the bus has none.
     * @since 1.0.0
     */
    public fun of(environment: (String) -> String?): FilePath? {
        val address = environment(ADDRESS)
        val addresses = address.orEmpty().split(';')
        val named = addresses.firstNotNullOfOrNull(::pathOf)
        return named ?: defaultOf(environment).takeIf { address.isNullOrBlank() }
    }

    /**
     * Reads the address of the system bus from `DBUS_SYSTEM_BUS_ADDRESS`, or takes `/run/dbus/system_bus_socket` when
     * none is set.
     *
     * @param environment the variables of the environment.
     * @return the path of the socket, or `null` if the address that is set names no socket Kiro can reach.
     * @since 1.0.0
     */
    public fun system(environment: (String) -> String?): FilePath? {
        val address = environment(SYSTEM)
        if (address.isNullOrBlank()) return parsed(SYSTEM_SOCKET)
        return address.split(';').firstNotNullOfOrNull(::pathOf)
    }

    private fun defaultOf(environment: (String) -> String?): FilePath? {
        val runtime = environment(RUNTIME)?.ifBlank { null }
        return runtime?.let(::parsed)?.resolve("bus")
    }

    private fun pathOf(address: String): FilePath? {
        if (!address.startsWith(TRANSPORT)) return null
        val parameters = address.removePrefix(TRANSPORT).split(',')
        val named = parameters.firstOrNull { parameter -> parameter.startsWith(PATH) }
        val path = named.orEmpty().removePrefix(PATH)
        val decoded = unescaped(path)
        return decoded?.ifEmpty { null }?.let(::parsed)
    }

    private fun parsed(text: String): FilePath? = FilePath.parseOrNull(text, PathStyle.Posix)

    private fun unescaped(text: String): String? {
        val parts = text.split('%')
        val decoded = parts.drop(1).map(::partOf)
        if (null in decoded) return null
        val bytes = decoded.filterNotNull().fold(parts.first().encodeToByteArray(), ByteArray::plus)
        return bytes.decodeToString()
    }

    private fun partOf(part: String): ByteArray? {
        val code = part.take(ESCAPE_LENGTH).toIntOrNull(HEX) ?: return null
        return byteArrayOf(code.toByte()) + part.drop(ESCAPE_LENGTH).encodeToByteArray()
    }
}
