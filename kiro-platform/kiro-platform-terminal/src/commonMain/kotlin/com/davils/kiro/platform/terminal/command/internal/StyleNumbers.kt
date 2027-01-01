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
import com.davils.kiro.platform.terminal.cell.internal.Pen
import com.davils.kiro.platform.terminal.cell.internal.StyleBits

private const val FRONT: Int = 38

private const val BACK: Int = 48

private const val UNDERLINE: Int = 58

private const val NAMED: Int = 16

private const val BRIGHT: Int = 8

private const val NORMAL: Int = 8

private const val LIGHT: Int = 52

private const val RED_SHIFT: Int = 16

private const val GREEN_SHIFT: Int = 8

private const val BYTE: Int = 0xFF

internal object StyleNumbers {
    private val numbers: Map<Int, String> = mapOf(
        StyleBits.BOLD to "1",
        StyleBits.FAINT to "2",
        StyleBits.ITALIC to "3",
        StyleBits.BLINK to "5",
        StyleBits.INVERSE to "7",
        StyleBits.HIDDEN to "8",
        StyleBits.STRUCK to "9",
        StyleBits.OVERLINED to "53",
    )

    fun of(pen: Pen): List<String> {
        val kind = StyleBits.underlineOf(pen.style)
        val styles = numbers.filterKeys { bit -> pen.style and bit != 0 }
        val places = listOfNotNull(
            "4:$kind".takeIf { kind != 0 },
            color(place = FRONT, bits = pen.front),
            color(place = BACK, bits = pen.back),
            color(place = UNDERLINE, bits = pen.underline),
        )
        return listOf("0") + styles.values + places
    }

    private fun short(place: Int, index: Int): String? {
        if (place == UNDERLINE || index >= NAMED) return null
        val first = (place - NORMAL).takeIf { index < BRIGHT } ?: place + LIGHT - BRIGHT
        return "${first + index}"
    }

    private fun color(place: Int, bits: Int): String? {
        val color = CellColor(bits)
        val indexed = color.index?.let { index -> short(place, index) ?: "$place:5:$index" }
        val rgb = color.rgb ?: return indexed
        val channels = listOf(rgb shr RED_SHIFT, rgb shr GREEN_SHIFT, rgb).map { value -> value and BYTE }
        return "$place:2::${channels.joinToString(":")}"
    }
}
