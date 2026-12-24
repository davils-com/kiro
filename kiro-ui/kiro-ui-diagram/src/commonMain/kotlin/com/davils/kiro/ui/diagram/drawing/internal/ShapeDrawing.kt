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

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import com.davils.kiro.ui.diagram.picture.internal.Mark
import com.davils.kiro.ui.diagram.picture.internal.Measures
import com.davils.kiro.ui.diagram.picture.internal.Outlines
import com.davils.kiro.ui.diagram.picture.internal.ShapeLook
import com.davils.kiro.ui.diagram.view.DiagramShapeStyle
import com.davils.kiro.ui.diagram.view.DiagramStyle

internal class ShapeDrawing(private val style: DiagramStyle, private val unit: Float) {
    fun draw(scope: DrawScope, mark: Mark.Shape) {
        val look = lookOf(mark.look)
        if (look == null) scope.solid(mark)
        look?.let { shape -> scope.framed(mark = mark, look = shape) }
    }

    fun textColorOf(look: ShapeLook?): Color = look?.let(::lookOf)?.color ?: style.line.labelColor

    private fun lookOf(look: ShapeLook): DiagramShapeStyle? = when (look) {
        ShapeLook.Node -> style.node
        ShapeLook.Group -> style.group
        ShapeLook.Note -> style.note
        ShapeLook.Solid -> null
    }

    private fun DrawScope.framed(mark: Mark.Shape, look: DiagramShapeStyle) {
        painted(path = pathOf(mark = mark, radius = look.cornerRadius.toPx()), look = look)
        inner(mark = mark, look = look)
    }

    private fun DrawScope.painted(path: Path, look: DiagramShapeStyle) {
        drawPath(path = path, color = look.fill)
        drawPath(path = path, color = look.border.color, style = Stroke(look.border.width.toPx()))
    }

    private fun DrawScope.solid(mark: Mark.Shape) {
        val color = style.line.color
        val radius = mark.bounds.minDimension / 2
        val isEnd = mark.shape == NodeShape.End
        val width = style.line.width.toPx()
        if (mark.shape == NodeShape.Bar) {
            drawRoundRect(
                color = color,
                topLeft = mark.bounds.topLeft,
                size = mark.bounds.size,
                cornerRadius = CornerRadius(radius),
            )
            return
        }
        drawCircle(color = color, radius = radius * END_DOT.takeIf { isEnd }.orOne(), center = mark.bounds.center)
        if (isEnd) {
            drawCircle(color = color, radius = radius - width / 2, center = mark.bounds.center, style = Stroke(width))
        }
    }

    private fun Float?.orOne(): Float = this ?: 1f

    private fun DrawScope.inner(mark: Mark.Shape, look: DiagramShapeStyle) {
        val bounds = mark.bounds
        val ring = Measures.RING * unit
        val lines = when (mark.shape) {
            NodeShape.DoubleCircle -> {
                oval(bounds.deflate(ring / 2))
            }

            NodeShape.Subroutine -> {
                Path().apply {
                    line(x = bounds.left + ring, bounds = bounds)
                    line(x = bounds.right - ring, bounds = bounds)
                }
            }

            NodeShape.Cylinder -> {
                Path().apply {
                    val cap = Size(width = bounds.width, height = Measures.CAP * unit * 2)
                    val lid = Rect(offset = bounds.topLeft, size = cap)
                    addArc(oval = lid, startAngleDegrees = 0f, sweepAngleDegrees = HALF_TURN)
                }
            }

            NodeShape.Note -> {
                fold(bounds)
            }

            NodeShape.Person -> {
                person(bounds)
            }

            NodeShape.Rectangle, NodeShape.Rounded, NodeShape.Stadium, NodeShape.Circle, NodeShape.Diamond -> {
                null
            }

            NodeShape.Hexagon, NodeShape.Parallelogram, NodeShape.ParallelogramBack, NodeShape.Trapezoid -> {
                null
            }

            NodeShape.TrapezoidUpsideDown, NodeShape.Flag, NodeShape.Start, NodeShape.End, NodeShape.Bar -> {
                null
            }
        }
        val stroke = Stroke(look.border.width.toPx())
        lines?.let { path -> drawPath(path = path, color = look.border.color, style = stroke) }
    }

    private fun Path.line(x: Float, bounds: Rect) {
        moveTo(x = x, y = bounds.top)
        lineTo(x = x, y = bounds.bottom)
    }

    private fun oval(bounds: Rect): Path = Path().apply { addOval(bounds) }

    private fun fold(bounds: Rect): Path {
        val fold = FOLD * unit
        val corner = Offset(x = bounds.right - fold, y = bounds.top + fold)
        val start = Offset(x = corner.x, y = bounds.top)
        return Curves.straight(listOf(start, corner, Offset(x = bounds.right, y = corner.y)))
    }

    private fun person(bounds: Rect): Path = Path().apply {
        val center = Offset(x = bounds.center.x, y = bounds.top + HEAD_PLACE * unit)
        addOval(Rect(center = center, radius = HEAD * unit))
        val shoulders = Rect(center = center + Offset(x = 0f, y = SHOULDER_PLACE * unit), radius = SHOULDERS * unit)
        addArc(oval = shoulders, startAngleDegrees = HALF_TURN, sweepAngleDegrees = HALF_TURN)
    }

    private fun pathOf(mark: Mark.Shape, radius: Float): Path = when (mark.shape) {
        NodeShape.Rectangle, NodeShape.Subroutine -> rounded(bounds = mark.bounds, radius = radius / 2)
        NodeShape.Rounded, NodeShape.Person -> rounded(bounds = mark.bounds, radius = radius)
        NodeShape.Stadium, NodeShape.Bar -> rounded(bounds = mark.bounds, radius = mark.bounds.minDimension / 2)
        NodeShape.Circle, NodeShape.DoubleCircle, NodeShape.Start, NodeShape.End -> oval(mark.bounds)
        NodeShape.Cylinder -> cylinder(mark.bounds)
        NodeShape.Note -> note(mark.bounds)
        NodeShape.Diamond, NodeShape.Hexagon, NodeShape.Flag -> outline(mark)
        NodeShape.Parallelogram, NodeShape.ParallelogramBack -> outline(mark)
        NodeShape.Trapezoid, NodeShape.TrapezoidUpsideDown -> outline(mark)
    }

    private fun outline(mark: Mark.Shape): Path =
        Curves.straight(Outlines.of(shape = mark.shape, bounds = mark.bounds)).apply { close() }

    private fun rounded(bounds: Rect, radius: Float): Path = Path().apply {
        addRoundRect(RoundRect(rect = bounds, cornerRadius = CornerRadius(radius)))
    }

    private fun note(bounds: Rect): Path {
        val fold = FOLD * unit
        val points = listOf(
            bounds.topLeft,
            Offset(x = bounds.right - fold, y = bounds.top),
            Offset(x = bounds.right, y = bounds.top + fold),
            bounds.bottomRight,
            bounds.bottomLeft,
        )
        return Curves.straight(points).apply { close() }
    }

    private fun cylinder(bounds: Rect): Path = Path().apply {
        val cap = Size(width = bounds.width, height = Measures.CAP * unit * 2)
        val lid = Rect(offset = bounds.topLeft, size = cap)
        val floor = Rect(offset = Offset(x = bounds.left, y = bounds.bottom - cap.height), size = cap)
        arcTo(rect = lid, startAngleDegrees = HALF_TURN, sweepAngleDegrees = HALF_TURN, forceMoveTo = true)
        arcTo(rect = floor, startAngleDegrees = 0f, sweepAngleDegrees = HALF_TURN, forceMoveTo = false)
        close()
    }

    private companion object {
        const val HALF_TURN: Float = 180f
        const val END_DOT: Float = 0.5f
        const val FOLD: Float = 8f
        const val HEAD: Float = 6f
        const val HEAD_PLACE: Float = 14f
        const val SHOULDERS: Float = 11f
        const val SHOULDER_PLACE: Float = 19f
    }
}
