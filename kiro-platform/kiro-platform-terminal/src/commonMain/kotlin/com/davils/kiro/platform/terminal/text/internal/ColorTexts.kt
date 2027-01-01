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

import com.davils.kiro.platform.terminal.color.internal.ColorNames
import com.davils.kiro.platform.terminal.color.internal.ColorTable
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.ReplyText

private const val INDEXES: Int = 256

private const val INDEX_COMMAND: Int = 4

private const val RESTORE: Int = 100

private const val FIRST_NAMED: Int = 10

private const val ASK: String = "?"

internal class ColorTexts(private val machine: Machine) {
    private val colors: ColorTable = machine.colors

    fun indexes(text: String) {
        val parts = text.split(';')
        for (place in 1 until parts.size step 2) {
            val index = indexOf(parts[place - 1]) ?: continue
            change(command = INDEX_COMMAND, index = index, place = index, value = parts[place])
        }
    }

    fun restoreIndexes(text: String) {
        if (text.isEmpty()) return colors.restoreIndexes()
        text.split(';').forEach { part -> indexOf(part)?.let(colors::restore) }
    }

    private fun indexOf(text: String): Int? = text.toIntOrNull()?.takeIf { place -> place in 0 until INDEXES }

    fun named(number: Int, text: String) {
        if (number in RESTORED) return colors.restore(placeOf(number - RESTORE))
        text.split(';').forEachIndexed { step, value ->
            val command = number + step
            if (command in NAMED) change(command = command, index = null, place = placeOf(command), value = value)
        }
    }

    private fun placeOf(command: Int): Int = ColorTable.FRONT + command - FIRST_NAMED

    private fun change(command: Int, index: Int?, place: Int, value: String) {
        if (value == ASK) {
            val rgb = colors.of(place)
            return machine.replies.raw(ReplyText.color(number = command, index = index, rgb = rgb))
        }
        ColorNames.parse(value)?.let { rgb -> colors.change(place, rgb) }
    }

    companion object {
        val NAMED: IntRange = 10..19
        val RESTORED: IntRange = 110..119
    }
}
