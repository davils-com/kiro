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

package com.davils.kiro.platform.terminal.command.internal

import com.davils.kiro.platform.terminal.cell.LineSize
import com.davils.kiro.platform.terminal.charset.internal.Charset
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.Writer
import com.davils.kiro.platform.terminal.mode.internal.Mode
import com.davils.kiro.platform.terminal.parser.internal.SequenceHeader

private const val SETS: String = "()*+"

private const val LATIN_SETS: String = "-./"

internal class EscapeCommands(
    private val machine: Machine,
    writer: Writer,
    reset: () -> Unit,
) {
    private val cursor = machine.cursor

    private val plain: Map<Char, () -> Unit> = mapOf(
        '7' to machine::save,
        '8' to machine::restore,
        'D' to writer::index,
        'M' to writer::reverseIndex,
        'E' to {
            writer.carriageReturn()
            writer.index()
        },
        'H' to { machine.tabs[cursor.x] = true },
        'N' to { cursor.charsets.shiftOnce(2) },
        'O' to { cursor.charsets.shiftOnce(LAST_SET) },
        'n' to { cursor.charsets.shift(2) },
        'o' to { cursor.charsets.shift(LAST_SET) },
        'Z' to machine::tellDevice,
        'c' to reset,
        '=' to { machine.modes[Mode.Keypad] = true },
        '>' to { machine.modes[Mode.Keypad] = false },
        '6' to ::back,
        '9' to ::forward,
    )

    private val lines: Map<Char, LineSize> = mapOf(
        '3' to LineSize.DoubleTop,
        '4' to LineSize.DoubleBottom,
        '5' to LineSize.Normal,
        '6' to LineSize.DoubleWidth,
    )

    fun run(header: SequenceHeader) {
        val final = header.final.toChar()
        when (val first = header.intermediate.toChar()) {
            '\u0000' -> plain[final]?.invoke()
            '#' -> line(final)
            in SETS -> assign(SETS.indexOf(first), header)
            in LATIN_SETS -> assign(LATIN_SETS.indexOf(first) + 1, header)
        }
    }

    private fun assign(place: Int, header: SequenceHeader) {
        val second = header.prefix.takeIf { code -> code != 0 }?.toChar()
        cursor.charsets.assign(place, Charset.named("${second ?: ""}${header.final.toChar()}"))
    }

    private fun line(final: Char) {
        if (final == '8') return align()
        machine.row.lineSize = lines[final] ?: return
        cursor.move(x = cursor.x.coerceAtMost(machine.lineEnd - 1), y = cursor.y)
    }

    private fun align() {
        machine.limitRows(top = 0, bottom = machine.rows)
        machine.freeColumns()
        machine.screen.clear(0)
        cursor.pen.clear()
        machine.screen.rows.forEach { row ->
            for (column in 0 until machine.columns) row.put(column = column, code = 'E'.code, pen = cursor.pen)
        }
        cursor.move(x = 0, y = 0)
    }

    private fun back() {
        val region = machine.region
        if (cursor.x != region.left) return cursor.move(x = (cursor.x - 1).coerceAtLeast(0), y = cursor.y)
        for (y in region.top until region.bottom) {
            val row = machine.screen[y]
            row.split(region.right - 1)
            row.take(source = row, from = region.left, to = region.left + 1, count = region.width - 1)
            row.erase(from = region.left, to = region.left + 1, back = cursor.pen.back)
        }
    }

    private fun forward() {
        val region = machine.region
        val last = machine.columns - 1
        if (cursor.x != region.right - 1) return cursor.move(x = (cursor.x + 1).coerceAtMost(last), y = cursor.y)
        for (y in region.top until region.bottom) {
            val row = machine.screen[y]
            row.split(region.left + 1)
            row.take(source = row, from = region.left + 1, to = region.left, count = region.width - 1)
            row.erase(from = region.right - 1, to = region.right, back = cursor.pen.back)
        }
    }

    private companion object {
        const val LAST_SET: Int = 3
    }
}
