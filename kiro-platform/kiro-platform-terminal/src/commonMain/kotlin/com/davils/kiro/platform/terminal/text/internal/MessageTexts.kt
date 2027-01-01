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

import com.davils.kiro.platform.terminal.ProgressState
import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.command.internal.PlainTexts
import com.davils.kiro.platform.terminal.machine.internal.Machine

private const val LONGEST_TITLE: Int = 256

private const val LONGEST_BODY: Int = 2_048

private const val MOST_OPEN: Int = 16

private const val MOST_PERCENT: Int = 100

private val NUMBERED: Regex = Regex("""\d+(;.*)?""")

internal class MessageTexts(private val machine: Machine, private val folders: FolderTexts) {
    private val open: MutableMap<String, Pair<String, String>> = mutableMapOf()

    fun short(text: String) {
        if (text.startsWith("4;")) return progress(text.split(';'))
        if (text.startsWith("9;")) return folders.path(text.removePrefix("9;"))
        if (!NUMBERED.matches(text)) tell(title = "", body = text)
    }

    fun named(text: String) {
        val parts = text.split(';', limit = PARTS)
        if (parts.first() != "notify" || parts.size < 2) return
        val body = parts.getOrNull(2)
        tell(title = parts[1].takeIf { body != null }.orEmpty(), body = body ?: parts[1])
    }

    fun kitty(text: String) {
        val data = text.substringAfter(delimiter = ';', missingDelimiterValue = "")
        val keys = keysOf(text.substringBefore(';'))
        val decoded = Base64Texts.decode(data)?.decodeToString()
        val payload = data.takeUnless { keys["e"] == "1" } ?: decoded
        val part = keys["p"] ?: TITLE
        if (payload == null || part !in PARTS_OF_KITTY) return
        val id = keys["i"].orEmpty().take(LONGEST_TITLE)
        val known = open.remove(id) ?: "" to ""
        val title = (known.first + payload).takeIf { part == TITLE } ?: known.first
        val body = (known.second + payload).takeIf { part == BODY } ?: known.second
        if (keys["d"] == "0") return keep(id, title.take(LONGEST_BODY) to body.take(LONGEST_BODY))
        tell(title = title.takeIf { body.isNotEmpty() }.orEmpty(), body = body.ifEmpty { title })
    }

    private fun keysOf(text: String): Map<String, String> = text.split(':').associate { part ->
        part.substringBefore('=') to part.substringAfter(delimiter = '=', missingDelimiterValue = "")
    }

    private fun keep(id: String, message: Pair<String, String>) {
        if (open.size == MOST_OPEN) open.remove(open.keys.first())
        open[id] = message
    }

    private fun tell(title: String, body: String) {
        val shown = PlainTexts.lines(body, LONGEST_BODY)
        val named = PlainTexts.line(title, LONGEST_TITLE)
        if (shown.isNotEmpty()) machine.tell(TerminalEvent.Notification(title = named, body = shown))
    }

    private fun progress(parts: List<String>) {
        val number = parts.getOrNull(1)?.toIntOrNull() ?: return
        val state = ProgressState.entries.getOrNull(number) ?: return
        val percent = parts.getOrNull(2)?.toIntOrNull()
        val isKnown = state != ProgressState.None && state != ProgressState.Unknown
        val shown = percent?.coerceIn(minimumValue = 0, maximumValue = MOST_PERCENT).takeIf { isKnown }
        machine.tell(TerminalEvent.Progress(state = state, percent = shown))
    }

    private companion object {
        const val PARTS: Int = 3
        const val TITLE: String = "title"
        const val BODY: String = "body"
        val PARTS_OF_KITTY: Set<String> = setOf(TITLE, BODY)
    }
}
