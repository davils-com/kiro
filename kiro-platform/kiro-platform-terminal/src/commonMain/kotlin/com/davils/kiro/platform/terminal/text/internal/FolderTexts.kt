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

package com.davils.kiro.platform.terminal.text.internal

import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.machine.internal.Machine

private const val LONGEST: Int = 4_096

private const val RADIX: Int = 16

private const val HEX: Int = 2

private val SCHEMES: List<String> = listOf("file://", "kitty-shell-cwd://")

internal class FolderTexts(private val machine: Machine) {
    fun address(text: String) {
        val scheme = SCHEMES.firstOrNull { known -> text.startsWith(known) } ?: return
        val rest = text.removePrefix(scheme)
        val host = rest.substringBefore('/')
        val given = rest.removePrefix(host)
        val path = given.takeIf { scheme != SCHEMES.first() } ?: decoded(given)
        if (!path.isNullOrEmpty()) tell(path = path, host = host.ifEmpty { null })
    }

    fun path(text: String) {
        tell(path = text.trim().removeSurrounding("\""), host = null)
    }

    private fun tell(path: String, host: String?) {
        val isFine = path.length in 1..LONGEST && path.none(Char::isISOControl)
        if (isFine) machine.tell(TerminalEvent.Folder(path = path, host = host))
    }

    companion object {
        private fun codeOf(digits: String): Int? = digits.takeIf { text -> text.length == HEX }?.toIntOrNull(RADIX)

        fun decoded(text: String): String? {
            val parts = text.split('%')
            val codes = parts.drop(1).map { part -> codeOf(part.take(HEX)) }
            if (null in codes) return null
            val bytes = codes.filterNotNull().zip(parts.drop(1)) { code, part ->
                byteArrayOf(code.toByte()) + part.drop(HEX).encodeToByteArray()
            }
            val path = bytes.fold(parts.first().encodeToByteArray(), ByteArray::plus)
            return path.decodeToString()
        }
    }
}
