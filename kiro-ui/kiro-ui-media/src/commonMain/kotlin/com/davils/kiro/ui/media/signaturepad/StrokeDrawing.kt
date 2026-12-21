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

package com.davils.kiro.ui.media.signaturepad

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

internal fun smoothPath(points: List<Offset>, path: Path = Path()): Path {
    path.rewind()
    val first = points.firstOrNull() ?: return path
    path.moveTo(x = first.x, y = first.y)
    for (index in 1 until points.size) {
        val from = points[index - 1]
        val middle = (from + points[index]) / 2f
        path.quadraticTo(x1 = from.x, y1 = from.y, x2 = middle.x, y2 = middle.y)
    }
    val last = points.last()
    path.lineTo(x = last.x, y = last.y)
    return path
}

internal fun scaled(stroke: SignatureStroke, size: Size): List<Offset> =
    stroke.points.map { point -> Offset(x = point.x * size.width, y = point.y * size.height) }

internal fun DrawScope.drawStroke(points: List<Offset>, path: Path, color: Color, width: Float) {
    val first = points.firstOrNull() ?: return
    if (points.size == 1) {
        drawCircle(color = color, radius = width / 2f, center = first)
        return
    }
    drawPath(path = path, color = color, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
