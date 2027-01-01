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

package com.davils.kiro.platform.terminal.process.internal.windows

import com.davils.kiro.platform.terminal.process.ProcessCommand
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment

private const val QUOTE: Char = '"'

private const val SLASH: Char = '\\'

internal object WindowsTexts {
    fun line(command: ProcessCommand): String {
        val parts = listOf(command.program) + command.arguments
        return parts.joinToString(separator = " ") { part -> quoted(part) }
    }

    fun environment(values: Map<String, String>): String {
        val names = values.keys.sortedWith(String.CASE_INSENSITIVE_ORDER)
        return names.joinToString(separator = "") { name -> "$name=${values[name]}\u0000" }
    }

    fun wide(arena: Arena, text: String): MemorySegment = arena.allocateFrom("$text\u0000", Charsets.UTF_16LE)

    private fun quoted(text: String): String {
        val isPlain = text.isNotEmpty() && text.none { char -> char == QUOTE || char.isWhitespace() }
        if (isPlain) return text
        val written = StringBuilder().append(QUOTE)
        var slashes = 0
        text.forEach { char ->
            if (char == QUOTE) written.append("$SLASH".repeat(slashes + 1))
            slashes = (slashes + 1).takeIf { char == SLASH } ?: 0
            written.append(char)
        }
        val closed = written.append("$SLASH".repeat(slashes)).append(QUOTE)
        return closed.toString()
    }
}
