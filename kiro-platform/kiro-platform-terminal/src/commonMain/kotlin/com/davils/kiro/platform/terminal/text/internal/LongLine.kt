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

import com.davils.kiro.platform.terminal.cell.TerminalLine
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.frame.TerminalRange

internal class LongLine(private val first: Long, private val lines: List<TerminalLine>) {
    private val places: MutableList<TerminalPlace> = mutableListOf()

    val text: String = buildString {
        lines.forEachIndexed { index, line ->
            val end = line.length.takeUnless { line.isWrapped } ?: line.columns
            for (column in 0 until end) {
                val part = partOf(line, column)
                append(part)
                repeat(part.length) { places += TerminalPlace(line = first + index, column = column) }
            }
        }
    }

    val last: Long get() = first + lines.size - 1

    fun rangeOf(from: Int, to: Int): TerminalRange {
        val end = places[to - 1]
        val line = lines[(end.line - first).toInt()]
        val width = 2.takeIf { line.styleAt(end.column).isWide } ?: 1
        return TerminalRange.of(from = places[from], to = TerminalPlace(line = end.line, column = end.column + width))
    }

    fun indexOf(place: TerminalPlace): Int = places.indexOfLast { known -> known <= place }

    private fun partOf(line: TerminalLine, column: Int): String {
        if (line.styleAt(column).isSilent) return ""
        return line.textAt(column).ifEmpty { " " }
    }
}
