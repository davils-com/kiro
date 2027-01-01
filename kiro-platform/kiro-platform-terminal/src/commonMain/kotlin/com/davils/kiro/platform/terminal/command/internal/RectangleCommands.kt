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

import com.davils.kiro.platform.terminal.cell.internal.Pen
import com.davils.kiro.platform.terminal.cell.internal.StyleBits
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters
import com.davils.kiro.platform.terminal.screen.internal.Region

private const val LEFT: Int = 1

private const val BOTTOM: Int = 2

private const val RIGHT: Int = 3

private const val STYLES: Int = 4

private const val TARGET_TOP: Int = 5

private const val TARGET_LEFT: Int = 6

private val PRINTED: IntRange = 32..126

private val REVERSIBLE: Map<Int, Int> = mapOf(
    0 to (StyleBits.BOLD or StyleBits.BLINK or StyleBits.INVERSE or StyleBits.UNDERLINE),
    1 to StyleBits.BOLD,
    4 to StyleBits.UNDERLINE,
    5 to StyleBits.BLINK,
    7 to StyleBits.INVERSE,
)

internal class RectangleCommands(private val machine: Machine, erasing: EraseCommands) {
    val table: Map<String, (SequenceParameters) -> Unit> = mapOf(
        "\$v" to ::copy,
        "\$x" to { given -> fill(given) },
        "\$z" to { given -> regionOf(given)?.let { region -> machine.screen.erase(region, machine.cursor.pen.back) } },
        "\${" to { given -> regionOf(given)?.let { region -> erasing.selective(listOf(region)) } },
        "\$r" to { given -> restyle(given) },
        "\$t" to { given -> reverse(given) },
    )

    private fun regionOf(given: SequenceParameters, from: Int = 0): Region? {
        val whole = Region.full(columns = machine.columns, rows = machine.rows)
        val origin = machine.region.takeIf { machine.cursor.isOrigin } ?: whole
        val top = origin.top + given.count(from) - 1
        val left = origin.left + given.count(from + LEFT) - 1
        val bottom = origin.top + given.number(index = from + BOTTOM, default = origin.height)
        val right = origin.left + given.number(index = from + RIGHT, default = origin.width)
        val region = Region(
            top = top,
            bottom = bottom.coerceAtMost(origin.bottom),
            left = left,
            right = right.coerceAtMost(origin.right),
        )
        return region.takeIf { found -> found.height > 0 && found.width > 0 }
    }

    private fun copy(given: SequenceParameters) {
        val region = regionOf(given) ?: return
        val top = given.count(TARGET_TOP) - 1
        val left = given.count(TARGET_LEFT) - 1
        val height = minOf(a = region.height, b = machine.rows - top)
        val width = minOf(a = region.width, b = machine.columns - left)
        if (height <= 0 || width <= 0) return
        val sources = (0 until height).map { step -> machine.screen[region.top + step].resized(machine.columns) }
        sources.forEachIndexed { step, source ->
            val target = machine.screen[top + step]
            target.split(left)
            target.split(left + width)
            target.take(source = source, from = region.left, to = left, count = width)
        }
    }

    private fun fill(given: SequenceParameters) {
        val code = given.number(index = 0, default = 0)
        val region = regionOf(given, from = 1) ?: return
        if (code !in PRINTED) return
        machine.screen.erase(region, 0)
        for (y in region.top until region.bottom) {
            for (x in region.left until region.right) {
                machine.screen[y].put(column = x, code = code, pen = machine.cursor.pen)
            }
        }
    }

    private fun restyle(given: SequenceParameters) {
        val region = regionOf(given) ?: return
        each(region) { pen -> StyleCommands.run(pen = pen, given = given, from = STYLES) }
    }

    private fun reverse(given: SequenceParameters) {
        val region = regionOf(given) ?: return
        val numbers = (STYLES until given.count).map { index -> given.number(index = index, default = 0) }
        val bits = numbers.ifEmpty { listOf(0) }.fold(0) { sum, number -> sum or (REVERSIBLE[number] ?: 0) }
        each(region) { pen ->
            val single = StyleBits.withUnderline(bits = 0, kind = 1)
            val isUnderlined = pen.style and StyleBits.UNDERLINE != 0
            pen.style = pen.style xor (bits and StyleBits.UNDERLINE.inv())
            if (bits and StyleBits.UNDERLINE != 0) {
                pen.style = pen.style and StyleBits.UNDERLINE.inv() or (single.takeUnless { isUnderlined } ?: 0)
            }
        }
    }

    private fun each(region: Region, change: (Pen) -> Unit) {
        val pen = Pen()
        for (y in region.top until region.bottom) {
            machine.screen[y].recolor(from = region.left, to = region.right) { cells, column ->
                val place = cells.style[column] and StyleBits.PLACE
                pen.front = cells.front[column]
                pen.back = cells.back[column]
                pen.style = cells.style[column]
                change(pen)
                cells.front[column] = pen.front
                cells.back[column] = pen.back
                cells.style[column] = pen.style and StyleBits.PLACE.inv() or place
            }
        }
    }
}
