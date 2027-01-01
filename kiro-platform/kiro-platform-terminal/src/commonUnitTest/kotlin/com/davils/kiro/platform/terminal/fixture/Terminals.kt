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

package com.davils.kiro.platform.terminal.fixture

import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.TerminalSettings
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.cell.CellStyle
import com.davils.kiro.platform.terminal.cell.TerminalLine
import com.davils.kiro.platform.terminal.cell.TerminalLink
import com.davils.kiro.platform.terminal.cursor.TerminalCursor
import com.davils.kiro.platform.terminal.frame.TerminalPlace

internal const val ESC: String = "\u001B"

internal const val CSI: String = "\u001B["

internal const val OSC: String = "\u001B]"

internal const val DCS: String = "\u001BP"

internal const val ST: String = "\u001B\\"

internal fun terminal(columns: Int = 10, rows: Int = 4, settings: TerminalSettings = TerminalSettings()): Terminal =
    Terminal(settings = settings, size = TerminalSize(columns = columns, rows = rows))

internal fun Terminal.say(text: String): Terminal {
    feed(text.encodeToByteArray())
    return this
}

internal fun Terminal.line(row: Int): TerminalLine = frame().lines[row]

internal fun Terminal.shown(): List<String> = frame().lines.map { line -> line.text() }

internal fun Terminal.past(): List<String> {
    val frame = frame()
    val lines = (frame.first until frame.bottom).map { number -> frame(number).lines.first() }
    return lines.map { line -> line.text() }
}

internal fun lines(vararg lines: String): String = lines.joinToString(separator = "\r\n")

internal fun Terminal.events(text: String): List<TerminalEvent> = say(text).takeEvents()

internal fun Terminal.linkAt(column: Int): TerminalLink? = line(0).linkAt(column)

internal fun Terminal.first(): String = shown().first()

internal fun Terminal.cursorAt(): String {
    val frame = frame()
    return "${frame.cursor.column},${frame.cursor.line - frame.bottom}"
}

private fun sized(columns: Int, rows: Int, text: String): Terminal = terminal(columns = columns, rows = rows).say(text)

internal fun shownAfter(text: String, columns: Int = 10, rows: Int = 4): List<String> =
    sized(columns = columns, rows = rows, text = text).shown()

internal fun firstAfter(text: String): String = shownAfter(text).first()

internal fun cursorAfter(text: String, columns: Int = 10): String =
    sized(columns = columns, rows = 4, text = text).cursorAt()

internal fun columnAfter(text: String, columns: Int = 10): String = cursorAfter(text, columns).substringBefore(',')

internal fun Terminal.cursor(): TerminalCursor = frame().cursor

internal fun Terminal.style(row: Int, column: Int): CellStyle = line(row).styleAt(column)

internal fun Terminal.place(row: Int, column: Int): TerminalPlace =
    TerminalPlace(line = frame().bottom + row, column = column)

internal fun Terminal.asked(text: String): String = visible(say(text).takeReplies())

internal fun visible(text: String): String = text.replace(oldValue = ESC, newValue = "^")
