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

package com.davils.kiro.platform.terminal.block.internal

import com.davils.kiro.platform.terminal.frame.TextSide

private const val MOST_SCALE: Int = 7

private const val MOST_PART: Int = 15

private const val MOST_KEYS: Int = 16

internal class TextSize private constructor(private val values: Map<String, Int>) {
    val scale: Int = (values["s"] ?: 1).coerceAtLeast(1)
    val width: Int = number("w")
    val x: Int = number("x")
    val y: Int = number("y")
    val across: TextSide = TextSide.entries[number("h")]
    val down: TextSide = TextSide.entries[number("v")]

    val share: Float
        get() {
            val lower = number("d")
            val upper = number("n")
            return (upper.toFloat() / lower).takeIf { upper in 1 until lower } ?: 1f
        }

    val isUsual: Boolean get() = scale == 1 && width == 0 && share == 1f

    private val isPart: Boolean get() = PARTS.any { key -> number(key) > 0 }

    private val isFine: Boolean
        get() {
            val whole = scale * width
            val isInside = x + columnsOf(whole) <= whole && y + rows() <= scale
            return !isPart || (isInside && x < whole && y < scale)
        }

    fun columnsOf(whole: Int): Int = number("c").takeIf { count -> count > 0 } ?: (whole - x)

    fun rows(): Int = number("r").takeIf { count -> count > 0 } ?: (scale - y)

    private fun number(key: String): Int = values[key] ?: 0

    companion object {
        private val PARTS: List<String> = listOf("x", "y", "c", "r")

        private val MOST: Map<String, Int> = mapOf(
            "s" to MOST_SCALE,
            "w" to MOST_SCALE,
            "n" to MOST_PART,
            "d" to MOST_PART,
            "v" to 2,
            "h" to 2,
            "x" to MOST_SCALE * MOST_SCALE - 1,
            "y" to MOST_SCALE - 1,
            "c" to MOST_SCALE * MOST_SCALE,
            "r" to MOST_SCALE,
        )

        fun of(text: String): TextSize? {
            val parts = text.split(':', limit = MOST_KEYS)
            val pairs = parts.map { part -> part.substringBefore('=') to part.substringAfter('=').toIntOrNull() }
            val known = pairs.filter { [key] -> key in MOST }
            val isRead = known.all { [key, value] -> value != null && value in 0..MOST.getValue(key) }
            if (!isRead) return null
            return TextSize(known.associate { [key, value] -> key to (value ?: 0) }).takeIf(TextSize::isFine)
        }
    }
}
