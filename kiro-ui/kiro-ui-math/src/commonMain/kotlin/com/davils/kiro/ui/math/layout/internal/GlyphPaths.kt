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

package com.davils.kiro.ui.math.layout.internal

import androidx.compose.ui.graphics.Path

private const val CURVE: Int = 6

internal class GlyphPaths {
    private val paths = mutableMapOf<Int, Path>()

    fun pathOf(glyph: Glyph): Path = paths.getOrPut(glyph.key) { read(glyph.outline) }

    private fun read(outline: String): Path {
        val path = Path()
        outline.split(' ').forEach { part ->
            val numbers = part.drop(1).split(',')
            val points = numbers.mapNotNull(String::toFloatOrNull)
            when (part.firstOrNull()) {
                'M' -> path.moveTo(x = points[0], y = points[1])
                'l' -> path.relativeLineTo(dx = points[0], dy = points[1])
                'c' -> path.curve(points)
                'Z' -> path.close()
            }
        }
        return path
    }

    private fun Path.curve(points: List<Float>) {
        if (points.size < CURVE) return
        val [x1, y1, x2, y2] = points
        val [x3, y3] = points.takeLast(2)
        relativeCubicTo(dx1 = x1, dy1 = y1, dx2 = x2, dy2 = y2, dx3 = x3, dy3 = y3)
    }
}
