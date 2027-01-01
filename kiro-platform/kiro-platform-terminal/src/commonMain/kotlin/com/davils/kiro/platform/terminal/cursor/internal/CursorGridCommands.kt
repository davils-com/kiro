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

package com.davils.kiro.platform.terminal.cursor.internal

import com.davils.kiro.platform.terminal.cell.CellColor
import com.davils.kiro.platform.terminal.cursor.CursorPaint
import com.davils.kiro.platform.terminal.cursor.CursorShape
import com.davils.kiro.platform.terminal.cursor.ExtraCursors
import com.davils.kiro.platform.terminal.cursor.TerminalCursor
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.ReplyForm
import com.davils.kiro.platform.terminal.machine.internal.ReplyText
import com.davils.kiro.platform.terminal.mode.internal.Mode
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters
import com.davils.kiro.platform.terminal.screen.internal.Region

private const val TEXT_PAINT: Int = 30

private const val PAINT: Int = 40

private const val ASK_CURSORS: Int = 100

private const val ASK_PAINTS: Int = 101

private const val SAME_SHAPE: Int = 29

private const val POINTS: Int = 2

private const val RECTANGLES: Int = 4

private const val RGB: Int = 2

private const val INDEXED: Int = 5

private const val RGB_PARTS: Int = 4

private const val BYTE: Int = 0xFF

private const val RED_SHIFT: Int = 16

private const val GREEN_SHIFT: Int = 8

internal class CursorGridCommands(private val machine: Machine) {
    private val grid = machine.cursorGrid
    private val shapes: Map<Int, CursorShape> =
        mapOf(1 to CursorShape.Block, 2 to CursorShape.Bar, 3 to CursorShape.Underline)

    val table: Map<String, (SequenceParameters) -> Unit> = mapOf("> q" to ::run)

    fun shown(top: Long): ExtraCursors {
        val isAtBottom = top == machine.screen.top
        val cursors = grid.all.map { [y, x, shape] ->
            TerminalCursor(
                column = x,
                line = top + y,
                shape = shapes[shape] ?: machine.shape,
                isBlinking = machine.modes[Mode.CursorBlink],
                isShown = true,
            )
        }
        val visible = cursors.takeIf { isAtBottom }.orEmpty()
        return ExtraCursors(cursors = visible, paint = grid.paint, textPaint = grid.textPaint)
    }

    private fun run(given: SequenceParameters) {
        if (given.count == 0) return machine.replies.sequence(ReplyForm.CursorsKnown)
        when (val kind = given.number(index = 0, default = 0)) {
            0, in shapes, SAME_SHAPE -> groupsOf(given).forEach { group -> put(kind, group) }
            TEXT_PAINT -> paintOf(given)?.let { paint -> grid.textPaint = paint }
            PAINT -> paintOf(given)?.let { paint -> grid.paint = paint }
            ASK_CURSORS -> machine.replies.raw(ReplyText.cursors(grid.all))
            ASK_PAINTS -> machine.replies.raw(ReplyText.cursorPaints(text = grid.textPaint, cursor = grid.paint))
        }
    }

    private fun groupsOf(given: SequenceParameters): List<List<Int>> {
        val groups = mutableListOf<List<Int>>()
        var index = given.groupEnd(0)
        while (index < given.count) {
            val end = given.groupEnd(index)
            groups += (index until end).map { place -> given.number(index = place, default = 0) }
            index = end
        }
        return groups
    }

    private fun put(shape: Int, group: List<Int>) {
        val numbers = group.drop(1)
        when (group.first()) {
            0 -> mark(shape = shape, from = machine.cursor.y to machine.cursor.x)
            POINTS -> points(shape, numbers)
            RECTANGLES -> rectangles(shape, numbers)
        }
    }

    private fun points(shape: Int, numbers: List<Int>) {
        wholeOf(numbers, POINTS).forEach { [y, x] -> mark(shape = shape, from = y - 1 to x - 1) }
    }

    private fun wholeOf(numbers: List<Int>, size: Int): List<List<Int>> =
        numbers.chunked(size).filter { part -> part.size == size }

    private fun rectangles(shape: Int, numbers: List<Int>) {
        if (numbers.isEmpty()) return grid.put(shape, Region.full(columns = machine.columns, rows = machine.rows))
        wholeOf(numbers, RECTANGLES).forEach { [top, left, bottom, right] ->
            mark(shape = shape, from = top - 1 to left - 1, to = bottom - 1 to right - 1)
        }
    }

    private fun mark(shape: Int, from: Pair<Int, Int>, to: Pair<Int, Int> = from) {
        val region = Region(
            top = from.first.coerceAtLeast(0),
            bottom = (to.first + 1).coerceAtMost(machine.rows),
            left = from.second.coerceAtLeast(0),
            right = (to.second + 1).coerceAtMost(machine.columns),
        )
        grid.put(shape, region)
    }

    private fun paintOf(given: SequenceParameters): CursorPaint? {
        val numbers = groupsOf(given).firstOrNull() ?: return null
        val isIndexed = numbers.size > 1 && numbers.first() == INDEXED && numbers[1] <= BYTE
        val isRgb = numbers.size >= RGB_PARTS && numbers.first() == RGB
        val index = numbers.takeIf { isIndexed }?.let { [_, place] -> CellColor.indexed(place) }
        val color = index ?: numbers.takeIf { isRgb }?.let { found -> CellColor.rgb(rgbOf(found)) }
        val isKnown = color != null || numbers.first() in 0..1
        return CursorPaint(isSwapped = numbers.first() == 1, color = color).takeIf { isKnown }
    }

    private fun rgbOf(numbers: List<Int>): Int {
        val [red, green, blue] = numbers.drop(1).map { part -> part.coerceAtMost(BYTE) }
        return red shl RED_SHIFT or (green shl GREEN_SHIFT) or blue
    }
}
