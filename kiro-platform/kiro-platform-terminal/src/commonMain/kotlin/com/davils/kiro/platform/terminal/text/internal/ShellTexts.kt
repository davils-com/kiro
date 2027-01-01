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

import com.davils.kiro.platform.terminal.command.internal.CommandLog
import com.davils.kiro.platform.terminal.unicode.internal.codeText

private const val LINE_KEY: String = "cmdline_url="

internal class ShellTexts(private val log: CommandLog, private val folders: FolderTexts) {
    fun mark(text: String) {
        val parts = text.split(';')
        when (parts.first()) {
            "A", "N" -> {
                log.promptStarts()
            }

            "B", "I" -> {
                log.inputStarts()
            }

            "C" -> {
                parts.firstOrNull { part -> part.startsWith(LINE_KEY) }?.let { part -> line(part) }
                log.outputStarts()
            }

            "D" -> {
                log.commandEnds(parts.getOrNull(1)?.toIntOrNull())
            }
        }
    }

    fun editorMark(text: String) {
        val parts = text.split(';')
        if (parts.first() == "E") log.commandIs(unescaped(parts.getOrNull(1).orEmpty()))
        val folder = parts.getOrNull(1)?.takeIf { part -> parts.first() == "P" && part.startsWith("Cwd=") }
        folder?.let { part -> folders.path(unescaped(part.removePrefix("Cwd="))) }
        mark(text)
    }

    private fun line(part: String) {
        FolderTexts.decoded(part.removePrefix(LINE_KEY))?.let(log::commandIs)
    }

    private fun unescaped(text: String): String {
        val plain = ESCAPED.replace(text) { found -> codeText(found.groupValues[1].toInt(RADIX)) }
        return plain.replace(oldValue = "\\\\", newValue = "\\")
    }

    private companion object {
        const val RADIX: Int = 16
        val ESCAPED: Regex = Regex("""\\x([0-9a-fA-F]{2})""")
    }
}
