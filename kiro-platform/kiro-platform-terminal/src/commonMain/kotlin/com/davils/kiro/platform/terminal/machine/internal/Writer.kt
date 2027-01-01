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

package com.davils.kiro.platform.terminal.machine.internal

import com.davils.kiro.platform.terminal.cell.internal.Row
import com.davils.kiro.platform.terminal.cell.internal.StyleBits
import com.davils.kiro.platform.terminal.mode.internal.Mode
import com.davils.kiro.platform.terminal.unicode.internal.CharacterTable
import com.davils.kiro.platform.terminal.unicode.internal.codeText
import com.davils.kiro.platform.terminal.unicode.internal.forEachCode

private const val LAST_ASCII: Int = 0x7F

private const val FIRST_JOINED: Int = 0x300

private const val LONGEST_CLUSTER: Int = 32

private const val KEYCAPS: String = "0123456789#*"

internal class Writer(private val machine: Machine) {
    private val cursor: CursorState = machine.cursor
    private val modes = machine.modes

    var last: Int = 0
        private set

    fun ascii(bytes: ByteArray, from: Int, to: Int) {
        last = bytes[to - 1].toInt()
        val isPlain = cursor.charsets.isPlain && !modes[Mode.Insert]
        if (!isPlain) {
            for (index in from until to) print(bytes[index].toInt())
            return
        }
        var index = from
        while (index < to) index += some(bytes = bytes, from = index, to = to)
    }

    private fun some(bytes: ByteArray, from: Int, to: Int): Int {
        if (cursor.isWrapPending) wrap()
        val row = machine.row
        if (row.blocks.isNotEmpty()) {
            put(code = bytes[from].toInt(), width = 1)
            return 1
        }
        val end = machine.lineEnd
        val column = cursor.x.coerceAtMost(end - 1)
        val count = minOf(a = to - from, b = end - column)
        row.split(column)
        row.split(column + count)
        row.putAscii(bytes = bytes, from = from, column = column, count = count, pen = cursor.pen)
        advance(column + count, end)
        return count
    }

    fun print(codePoint: Int) {
        val isPlain = cursor.charsets.isPlain || codePoint > LAST_ASCII
        val code = codePoint.takeIf { isPlain } ?: cursor.charsets.map(codePoint)
        last = code
        if (code >= FIRST_JOINED && join(code)) return
        val kind = CharacterTable.kindOf(code)
        if (kind == CharacterTable.ZERO) return
        val isWidened = kind == CharacterTable.AMBIGUOUS && machine.settings.isAmbiguousWide
        val isWide = isWidened || kind == CharacterTable.WIDE
        put(code = code, width = 2.takeIf { isWide } ?: 1)
    }

    fun repeat(count: Int) {
        if (last == 0) return
        repeat(count.coerceAtMost(machine.columns * machine.rows)) { print(last) }
    }

    fun index() {
        val region = machine.region
        val isInside = cursor.x in region.left until region.right
        cursor.isWrapPending = false
        if (cursor.y == region.bottom - 1) {
            if (isInside) machine.screen.scrollUp(region = region, count = 1, back = cursor.pen.back)
            return
        }
        if (cursor.y < machine.rows - 1) cursor.y += 1
    }

    fun reverseIndex() {
        val region = machine.region
        val isInside = cursor.x in region.left until region.right
        cursor.isWrapPending = false
        if (cursor.y == region.top) {
            if (isInside) machine.screen.scrollDown(region = region, count = 1, back = cursor.pen.back)
            return
        }
        if (cursor.y > 0) cursor.y -= 1
    }

    fun carriageReturn() {
        cursor.move(x = machine.region.left.takeIf { left -> cursor.x >= left } ?: 0, y = cursor.y)
    }

    private fun put(code: Int, width: Int) {
        if (cursor.isWrapPending) wrap()
        pass()
        val end = machine.lineEnd
        if (width > end) return
        if (cursor.x + width > end) leave(end, width)
        val row = machine.row
        val column = cursor.x
        if (modes[Mode.Insert]) insert(row = row, column = column, count = width, end = end)
        row.split(column)
        row.split(column + width)
        row.put(column = column, code = code, pen = cursor.pen, bits = StyleBits.WIDE.takeIf { width == 2 } ?: 0)
        if (width == 2) row.put(column = column + 1, code = 0, pen = cursor.pen, bits = StyleBits.SECOND_HALF)
        advance(column + width, end)
    }

    private fun pass() {
        repeat(machine.rows) {
            val lower = machine.row.blocks.filter { slice -> slice.index > 0 }
            val slice = lower.firstOrNull { part -> cursor.x in part.from until part.to } ?: return
            advance(column = slice.to, end = machine.lineEnd)
            if (cursor.isWrapPending) wrap()
        }
    }

    private fun leave(end: Int, width: Int) {
        if (!modes[Mode.Wrap]) {
            cursor.x = end - width
            return
        }
        machine.row.split(cursor.x)
        machine.row.put(column = cursor.x, code = 0, pen = cursor.pen, bits = StyleBits.FILLER)
        wrap()
    }

    private fun insert(row: Row, column: Int, count: Int, end: Int) {
        row.split(column)
        row.split(end - count)
        row.take(source = row, from = column, to = column + count, count = end - column - count)
    }

    private fun advance(column: Int, end: Int) {
        cursor.x = column.coerceAtMost(end - 1)
        cursor.isWrapPending = column >= end && modes[Mode.Wrap]
    }

    fun wrap() {
        machine.row.isWrapped = true
        cursor.x = machine.region.left.takeIf { left -> cursor.x >= left } ?: 0
        index()
    }

    private fun join(code: Int): Boolean {
        val row = machine.row
        val start = before(row)
        val text = clusterAt(row, start)
        val isJoined = start >= 0 && isJoined(text, code)
        if (isJoined && text.length < LONGEST_CLUSTER) {
            row.cluster(start, text + codeText(code))
            if (code == CharacterTable.EMOJI_LOOK) widen(row = row, column = start, text = text)
        }
        return isJoined
    }

    private fun clusterAt(row: Row, column: Int): String {
        if (column < 0) return ""
        val cluster = row.cells.clusters?.get(column)
        return cluster ?: codeText(row.cells.text[column])
    }

    private fun isJoined(text: String, code: Int): Boolean {
        var regions = 0
        var previous = 0
        text.forEachCode { _, part ->
            previous = part
            if (CharacterTable.isRegion(part)) regions += 1
        }
        return CharacterTable.isJoined(last = previous, next = code, hasOpenRegion = regions == 1)
    }

    private fun before(row: Row): Int {
        val column = cursor.x.takeIf { cursor.isWrapPending } ?: cursor.x - 1
        if (column < 0) return -1
        val isSecond = row.cells.style[column] and StyleBits.SECOND_HALF != 0
        val start = (column - 1).takeIf { isSecond } ?: column
        return start.takeIf { place -> row.cells.text[place] != 0 } ?: -1
    }

    private fun widen(row: Row, column: Int, text: String) {
        val code = row.cells.text[column]
        val isEmoji = CharacterTable.isPictographic(code) || text in KEYCAPS
        val isNarrow = row.cells.style[column] and StyleBits.WIDE == 0
        val end = machine.lineEnd
        if (!isEmoji || !isNarrow || column + 2 > end) return
        row.split(column + 2)
        val cluster = clusterAt(row, column)
        row.restyle(column, row.cells.style[column] or StyleBits.WIDE)
        row.put(column = column + 1, code = 0, pen = cursor.pen, bits = StyleBits.SECOND_HALF)
        row.cluster(column, cluster)
        advance(column + 2, end)
    }
}
