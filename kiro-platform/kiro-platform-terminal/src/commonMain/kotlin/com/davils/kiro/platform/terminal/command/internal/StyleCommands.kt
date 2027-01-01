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

import com.davils.kiro.platform.terminal.cell.CellColor
import com.davils.kiro.platform.terminal.cell.UnderlineKind
import com.davils.kiro.platform.terminal.cell.internal.Pen
import com.davils.kiro.platform.terminal.cell.internal.StyleBits
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters

private const val BYTE: Int = 255

private const val RED_SHIFT: Int = 16

private const val GREEN_SHIFT: Int = 8

private const val BRIGHT: Int = 8

private const val DIRECT: Int = 2

private const val INDEXED: Int = 5

private const val RGB_LENGTH: Int = 4

private const val LONG_RGB_LENGTH: Int = 5

private const val CHANNELS: Int = 3

private const val UNDERLINED: Int = 4

private val FRONTS: IntRange = 30..37

private val BACKS: IntRange = 40..47

private val BRIGHT_FRONTS: IntRange = 90..97

private val BRIGHT_BACKS: IntRange = 100..107

internal object StyleCommands {
    private val added: Map<Int, Int> = mapOf(
        1 to StyleBits.BOLD,
        2 to StyleBits.FAINT,
        3 to StyleBits.ITALIC,
        5 to StyleBits.BLINK,
        6 to StyleBits.BLINK,
        7 to StyleBits.INVERSE,
        8 to StyleBits.HIDDEN,
        9 to StyleBits.STRUCK,
        53 to StyleBits.OVERLINED,
    )

    private val removed: Map<Int, Int> = mapOf(
        22 to (StyleBits.BOLD or StyleBits.FAINT),
        23 to StyleBits.ITALIC,
        24 to StyleBits.UNDERLINE,
        25 to StyleBits.BLINK,
        27 to StyleBits.INVERSE,
        28 to StyleBits.HIDDEN,
        29 to StyleBits.STRUCK,
        55 to StyleBits.OVERLINED,
    )

    private val plain: Map<Int, (Pen) -> Unit> = mapOf(
        0 to Pen::reset,
        21 to { pen -> underline(pen, UnderlineKind.Double.ordinal) },
        39 to { pen -> pen.front = 0 },
        49 to { pen -> pen.back = 0 },
        59 to { pen -> pen.underline = 0 },
    )

    private val painted: Map<Int, (Pen, Int) -> Unit> = mapOf(
        38 to { pen, bits -> pen.front = bits },
        48 to { pen, bits -> pen.back = bits },
        58 to { pen, bits -> pen.underline = bits },
    )

    fun run(pen: Pen, given: SequenceParameters, from: Int = 0) {
        if (given.count <= from) return pen.reset()
        var index = from
        while (index < given.count) index = step(pen = pen, given = given, index = index)
    }

    private fun step(pen: Pen, given: SequenceParameters, index: Int): Int {
        val end = given.groupEnd(index)
        when (val number = given.number(index = index, default = 0)) {
            UNDERLINED -> underline(pen, given.number(index = index + 1, default = 1).takeIf { end > index + 1 } ?: 1)
            in painted -> return color(pen = pen, given = given, index = index, end = end)
            in plain -> plain.getValue(number)(pen)
            in FRONTS -> pen.front = CellColor.indexed(number - FRONTS.first).bits
            in BACKS -> pen.back = CellColor.indexed(number - BACKS.first).bits
            in BRIGHT_FRONTS -> pen.front = CellColor.indexed(number - BRIGHT_FRONTS.first + BRIGHT).bits
            in BRIGHT_BACKS -> pen.back = CellColor.indexed(number - BRIGHT_BACKS.first + BRIGHT).bits
            in added -> pen.style = pen.style or added.getValue(number)
            in removed -> pen.style = pen.style and removed.getValue(number).inv()
        }
        return end
    }

    private fun underline(pen: Pen, kind: Int) {
        if (kind in UnderlineKind.entries.indices) pen.style = StyleBits.withUnderline(pen.style, kind)
    }

    private fun color(pen: Pen, given: SequenceParameters, index: Int, end: Int): Int {
        val isGrouped = end > index + 1
        val kind = given.number(index = index + 1, default = 0)
        val length = (end - index - 1).takeIf { isGrouped } ?: RGB_LENGTH.takeIf { kind == DIRECT } ?: 2
        val start = index + 2
        val place = (start + 1).takeIf { isGrouped && length >= LONG_RGB_LENGTH } ?: start
        val color = given.takeIf { kind == DIRECT }?.let { direct(given, place) }
            ?: indexed(given.number(index = start, default = 0)).takeIf { kind == INDEXED }
        if (color != null) painted[given.raw(index)]?.invoke(pen, color.bits)
        return end.takeIf { isGrouped } ?: index + 1 + length
    }

    private fun indexed(index: Int): CellColor? = index.takeIf { number -> number <= BYTE }?.let(CellColor::indexed)

    private fun direct(given: SequenceParameters, start: Int): CellColor? {
        val channels = (0 until CHANNELS).map { place -> given.number(index = start + place, default = 0) }
        if (channels.any { value -> value > BYTE }) return null
        val [red, green, blue] = channels
        return CellColor.rgb(red shl RED_SHIFT or (green shl GREEN_SHIFT) or blue)
    }
}
