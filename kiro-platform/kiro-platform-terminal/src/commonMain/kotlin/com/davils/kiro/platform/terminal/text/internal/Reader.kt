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
import com.davils.kiro.platform.terminal.frame.FoundLink
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.frame.TerminalRange
import com.davils.kiro.platform.terminal.screen.internal.Screen
import com.davils.kiro.platform.terminal.search.TerminalQuery

private const val MOST_JOINED: Int = 200

private const val MOST_READS: Int = 2_000_000

internal class Reader(private val screen: Screen) {
    private val first: Long get() = screen.history.dropped

    private val last: Long get() = screen.top + screen.height - 1

    fun text(range: TerminalRange): String {
        val builder = StringBuilder()
        for (number in maxOf(a = range.start.line, b = first)..minOf(a = range.end.line, b = last)) {
            val line = lineAt(number) ?: return builder.toString()
            val cells = range.cellsOf(number, line.columns)
            val part = cells?.let { found -> line.text(from = found.first, to = found.last + 1) }.orEmpty()
            val isJoined = line.isWrapped && !range.isBlock
            builder.append(part.takeIf { isJoined } ?: part.trimEnd())
            if (!isJoined && number < range.end.line) builder.append('\n')
        }
        return builder.toString()
    }

    fun whole(place: TerminalPlace): TerminalRange {
        val line = longLineAt(place.line)
        return TerminalRange.of(
            from = TerminalPlace(line = startOf(place.line), column = 0),
            to = TerminalPlace(line = line.last, column = screen.columns),
        )
    }

    fun word(place: TerminalPlace, separators: String): TerminalRange? {
        val line = longLineAt(place.line)
        val index = line.indexOf(place)
        if (index < 0 || place.column >= lineAt(place.line)?.length ?: 0) return null
        val isSeparator = isSeparator(line.text[index], separators)
        var from = index
        var to = index + 1
        while (from > 0 && isSeparator(line.text[from - 1], separators) == isSeparator) from -= 1
        while (to < line.text.length && isSeparator(line.text[to], separators) == isSeparator) to += 1
        return line.rangeOf(from, to)
    }

    fun link(place: TerminalPlace): FoundLink? {
        val line = lineAt(place.line)?.takeIf { found -> place.column in 0 until found.columns }
        val link = line?.linkAt(place.column) ?: return null
        val from = (place.column downTo 0).takeWhile { column -> line.linkAt(column) == link }.last()
        val to = (place.column until line.columns).takeWhile { column -> line.linkAt(column) == link }.last()
        val range = TerminalRange.of(
            from = TerminalPlace(line = place.line, column = from),
            to = TerminalPlace(line = place.line, column = to + 1),
        )
        return FoundLink(target = link.target, range = range)
    }

    fun match(place: TerminalPlace, pattern: Regex, trim: (text: String) -> String): FoundLink? {
        val line = longLineAt(place.line)
        val index = line.indexOf(place)
        val matches = pattern.findAll(BoundedText(line.text, ReadBudget(MOST_READS)))
        val asked = runCatching { matches.firstOrNull { match -> index in match.range } }
        val found = asked.getOrNull() ?: return null
        val kept = trim(found.value)
        val from = found.range.first
        val isInside = kept.isNotEmpty() && index < from + kept.length
        return FoundLink(kept, line.rangeOf(from, from + kept.length)).takeIf { isInside }
    }

    fun search(query: TerminalQuery, limit: Int, lines: LongRange): List<TerminalRange> {
        val regex = query.regex ?: return emptyList()
        val found = ArrayDeque<TerminalRange>()
        val lowest = maxOf(a = first, b = lines.first)
        var number = minOf(a = last, b = lines.last)
        while (number >= lowest && found.size < limit) {
            val line = longLineAt(number)
            val places = runCatching { placesIn(line, regex) }.getOrNull()
            found.addAll(index = 0, elements = places.orEmpty())
            val next = startOf(number) - 1
            number = next.takeIf { places != null } ?: Long.MIN_VALUE
        }
        return found.toList()
    }

    private fun placesIn(line: LongLine, regex: Regex): List<TerminalRange> {
        val text = BoundedText(line.text, ReadBudget(MOST_READS))
        val matches = regex.findAll(text).filterNot { match -> match.range.isEmpty() }
        val places = matches.map { match -> line.rangeOf(from = match.range.first, to = match.range.last + 1) }
        return places.toList()
    }

    fun longLineAt(number: Long): LongLine {
        val start = startOf(number)
        val lines = mutableListOf<TerminalLine>()
        var next: Long? = start
        while (next != null) {
            val line = lineAt(next)
            if (line != null) lines += line
            next = (next + 1).takeIf { line?.isWrapped == true && lines.size < MOST_JOINED }
        }
        return LongLine(first = start, lines = lines)
    }

    private fun startOf(number: Long): Long {
        var start = number
        while (start > first && number - start < MOST_JOINED && isWrapped(start - 1)) start -= 1
        return start
    }

    private fun isWrapped(number: Long): Boolean = screen.lineAt(number)?.isWrapped == true

    private fun lineAt(number: Long): TerminalLine? = screen.lineAt(number)?.line()

    private fun isSeparator(char: Char, separators: String): Boolean = char.isWhitespace() || char in separators
}
