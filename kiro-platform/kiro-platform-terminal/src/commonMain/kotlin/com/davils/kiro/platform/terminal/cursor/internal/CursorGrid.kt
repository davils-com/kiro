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

import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.cursor.CursorPaint
import com.davils.kiro.platform.terminal.screen.internal.Region

internal class CursorGrid {
    private val shapes: MutableMap<Pair<Int, Int>, Int> = linkedMapOf()

    var paint: CursorPaint = CursorPaint.Usual

    var textPaint: CursorPaint = CursorPaint.Usual

    val all: List<Triple<Int, Int, Int>>
        get() = shapes.entries.map { [place, shape] ->
            val [y, x] = place
            Triple(first = y, second = x, third = shape)
        }

    fun put(shape: Int, region: Region) {
        for (y in region.top until region.bottom) {
            for (x in region.left until region.right) {
                shapes.remove(y to x)
                if (shape != 0) shapes[y to x] = shape
            }
        }
    }

    fun fit(size: TerminalSize) {
        shapes.keys.removeAll { [y, x] -> y >= size.rows || x >= size.columns }
    }

    fun clear() {
        shapes.clear()
    }

    fun reset() {
        clear()
        paint = CursorPaint.Usual
        textPaint = CursorPaint.Usual
    }
}
