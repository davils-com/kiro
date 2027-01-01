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

package com.davils.kiro.platform.terminal.color.internal

import com.davils.kiro.platform.terminal.color.TerminalPalette

private const val FIRST_CUBE: Int = 16

private const val FIRST_GRAY: Int = 232

private const val CUBE: Int = 6

private const val GRAY_START: Int = 8

private const val GRAY_STEP: Int = 10

private const val CUBE_START: Int = 55

private const val CUBE_STEP: Int = 40

private const val RED_SHIFT: Int = 16

private const val GREEN_SHIFT: Int = 8

private const val INDEXES: Int = 256

private const val GRAY_RGB: Int = 0x1_0101

internal class ColorTable(var base: TerminalPalette) {
    private val changed: MutableMap<Int, Int> = mutableMapOf()
    private var shown: Map<Int, Int>? = null

    val changes: Map<Int, Int> get() = shown ?: changed.toMap().also { copy -> shown = copy }

    fun of(place: Int): Int = changed[place] ?: baseOf(place)

    fun change(place: Int, rgb: Int) {
        changed[place] = rgb
        shown = null
    }

    fun restore(place: Int) {
        changed.remove(place)
        shown = null
    }

    fun restoreIndexes() {
        changed.keys.removeAll { place -> place < INDEXES }
        shown = null
    }

    fun clear() {
        changed.clear()
        shown = null
    }

    private fun baseOf(place: Int): Int {
        if (place < INDEXES) return indexed(place, base.ansi)
        val named = mapOf(
            BACK to base.background,
            MOUSE_BACK to base.background,
            CURSOR to base.cursor,
            SELECTION_BACK to base.selection,
            SELECTION_FRONT to base.selectionText,
        )
        return named[place] ?: base.foreground
    }

    companion object {
        const val FRONT: Int = 256
        const val BACK: Int = 257
        const val CURSOR: Int = 258
        const val MOUSE_FRONT: Int = 259
        const val MOUSE_BACK: Int = 260
        const val SELECTION_BACK: Int = 263
        const val SELECTION_FRONT: Int = 265

        fun indexed(index: Int, ansi: List<Int>): Int {
            if (index < FIRST_CUBE) return ansi[index]
            val gray = (GRAY_START + (index - FIRST_GRAY) * GRAY_STEP) * GRAY_RGB
            return gray.takeIf { index >= FIRST_GRAY } ?: cube(index - FIRST_CUBE)
        }

        private fun cube(place: Int): Int {
            val red = level(place / (CUBE * CUBE))
            val green = level(place / CUBE % CUBE)
            return red shl RED_SHIFT or (green shl GREEN_SHIFT) or level(place % CUBE)
        }

        private fun level(step: Int): Int = (CUBE_START + step * CUBE_STEP).takeIf { step > 0 } ?: 0
    }
}
