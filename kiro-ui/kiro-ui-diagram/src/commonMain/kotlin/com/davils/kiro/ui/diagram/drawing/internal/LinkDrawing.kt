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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.davils.kiro.ui.diagram.model.internal.LinkEnd
import com.davils.kiro.ui.diagram.model.internal.LinkLine
import com.davils.kiro.ui.diagram.picture.internal.Mark
import com.davils.kiro.ui.diagram.view.DiagramLineStyle

internal class LinkDrawing(private val style: DiagramLineStyle, private val unit: Float) {
    fun draw(scope: DrawScope, mark: Mark.Line) {
        val started = shortened(points = mark.points, end = mark.start)
        val points = shortened(points = started.reversed(), end = mark.end).reversed()
        val path = Curves.smooth(points).takeIf { mark.isCurved } ?: Curves.straight(points)
        val width = with(scope) { style.width.toPx() }
        val dash = unit * DASH
        val stroke = Stroke(
            width = (width * 2).takeIf { mark.line == LinkLine.Thick } ?: width,
            cap = StrokeCap.Butt,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)).takeIf { mark.line == LinkLine.Dotted },
        )
        scope.drawPath(path = path, color = style.color, style = stroke)
        scope.end(end = mark.start, points = mark.points.reversed(), width = width)
        scope.end(end = mark.end, points = mark.points, width = width)
    }

    private fun shortened(points: List<Offset>, end: LinkEnd): List<Offset> {
        val first = points.firstOrNull()
        val next = points.firstOrNull { point -> point != first }
        val length = (Lengths[end] ?: 0f) * unit
        if (first == null || next == null) return points
        val way = next - first
        val step = minOf(a = length, b = way.getDistance() / 2)
        return listOf(first + way / way.getDistance() * step) + points.drop(1)
    }

    private fun DrawScope.end(end: LinkEnd, points: List<Offset>, width: Float) {
        val tip = points.lastOrNull()
        val before = points.lastOrNull { point -> point != tip }
        if (tip == null || before == null) return
        val way = (tip - before) / (tip - before).getDistance() * unit
        val side = Offset(x = -way.y, y = way.x)
        val back = tip - way * ARROW
        val wings = listOf(back + side * HALF_ARROW, back - side * HALF_ARROW)
        val middle = tip - way * DOT
        when (end) {
            LinkEnd.None -> Unit
            LinkEnd.Arrow -> drawPath(path = closed(listOf(tip) + wings), color = style.color)
            LinkEnd.Circle -> drawCircle(color = style.color, radius = unit * DOT, center = middle)
            LinkEnd.Open -> wings.forEach { wing -> stroke(from = wing, to = tip, width = width) }
            LinkEnd.Cross -> cross(middle = middle, arms = listOf(way + side, way - side), width = width)
        }
    }

    private fun DrawScope.cross(middle: Offset, arms: List<Offset>, width: Float) {
        arms.forEach { arm -> stroke(from = middle + arm * DOT, to = middle - arm * DOT, width = width) }
    }

    private fun DrawScope.stroke(from: Offset, to: Offset, width: Float) {
        drawLine(color = style.color, start = from, end = to, strokeWidth = width, cap = StrokeCap.Round)
    }

    private fun closed(points: List<Offset>): Path = Curves.straight(points).apply { close() }

    private companion object {
        const val DASH: Float = 4f
        const val ARROW: Float = 8f
        const val HALF_ARROW: Float = 4f
        const val DOT: Float = 3.5f
        val Lengths: Map<LinkEnd, Float> = mapOf(LinkEnd.Arrow to ARROW - 1, LinkEnd.Circle to DOT * 2)
    }
}
