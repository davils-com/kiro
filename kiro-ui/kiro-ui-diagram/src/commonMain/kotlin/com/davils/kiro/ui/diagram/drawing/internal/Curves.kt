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

package com.davils.kiro.ui.diagram.drawing.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path

internal object Curves {
    private const val INNER: Float = 4f
    private const val SIXTH: Float = 1f / 6f
    private const val THIRD: Float = 1f / 3f

    fun straight(points: List<Offset>): Path {
        val path = Path()
        points.firstOrNull()?.let { point -> path.start(point) }
        points.drop(1).forEach { point -> path.line(point) }
        return path
    }

    fun smooth(points: List<Offset>): Path {
        val path = Path()
        points.firstOrNull()?.let { point -> path.start(point) }
        points.windowed(size = 3).forEachIndexed { index, [before, point, after] ->
            if (index == 0) path.line((before * (INNER + 1) + point) * SIXTH)
            val first = (before * 2f + point) * THIRD
            val second = (before + point * 2f) * THIRD
            val end = (before + point * INNER + after) * SIXTH
            path.cubicTo(x1 = first.x, y1 = first.y, x2 = second.x, y2 = second.y, x3 = end.x, y3 = end.y)
        }
        val [before, last] = points.takeLast(2)
        val first = (before * 2f + last) * THIRD
        val second = (before + last * 2f) * THIRD
        val end = (before + last * (INNER + 1)) * SIXTH
        if (points.size > 2) {
            path.cubicTo(x1 = first.x, y1 = first.y, x2 = second.x, y2 = second.y, x3 = end.x, y3 = end.y)
        }
        path.line(last)
        return path
    }

    private fun Path.start(point: Offset) {
        moveTo(x = point.x, y = point.y)
    }

    private fun Path.line(point: Offset) {
        lineTo(x = point.x, y = point.y)
    }
}
