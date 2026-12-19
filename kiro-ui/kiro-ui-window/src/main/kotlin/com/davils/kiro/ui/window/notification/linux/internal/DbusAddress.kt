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

package com.davils.kiro.ui.window.notification.linux.internal

import java.nio.file.Path

private const val ADDRESS: String = "DBUS_SESSION_BUS_ADDRESS"

private const val RUNTIME: String = "XDG_RUNTIME_DIR"

private const val TRANSPORT: String = "unix:"

private const val PATH: String = "path="

private const val HEX: Int = 16

private const val ESCAPE_LENGTH: Int = 2

internal object DbusAddress {
    fun of(environment: (String) -> String?): Path? {
        val address = environment(ADDRESS)
        val addresses = address.orEmpty().split(';')
        val named = addresses.firstNotNullOfOrNull(::pathOf)
        return named ?: defaultOf(environment).takeIf { address.isNullOrBlank() }
    }

    private fun defaultOf(environment: (String) -> String?): Path? {
        val runtime = environment(RUNTIME)?.ifBlank { null }
        return runtime?.let { directory -> Path.of(directory, "bus") }
    }

    private fun pathOf(address: String): Path? {
        if (!address.startsWith(TRANSPORT)) return null
        val parameters = address.removePrefix(TRANSPORT).split(',')
        val named = parameters.firstOrNull { parameter -> parameter.startsWith(PATH) }
        val path = named.orEmpty().removePrefix(PATH)
        val decoded = unescaped(path)
        return decoded?.ifEmpty { null }?.let(Path::of)
    }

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
