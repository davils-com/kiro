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

package com.davils.kiro.ui.components.dial

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

internal fun DrawScope.dialRadius(thumbSize: Dp): Float = (size.minDimension - thumbSize.toPx()) / 2f

internal fun DrawScope.drawDialArc(start: Float, sweep: Float, radius: Float, stroke: Stroke, color: Color) {
    if (sweep <= 0f) return
    drawArc(
        color = color,
        startAngle = start,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(x = center.x - radius, y = center.y - radius),
        size = Size(width = radius * 2f, height = radius * 2f),
        style = stroke,
    )
}

internal fun DrawScope.drawDialThumb(position: Offset, thumbSize: Dp, color: Color, border: Border, ring: Border) {
    val radius = thumbSize.toPx() / 2f
    val edge = border.width.toPx()
    drawCircle(color = ring.color, radius = radius + ring.width.toPx(), center = position)
    drawCircle(color = color, radius = radius, center = position)
    if (edge <= 0f) return
    drawCircle(color = border.color, radius = radius - edge / 2f, center = position, style = Stroke(width = edge))
}

internal fun DrawScope.drawDialTicks(
    geometry: DialGeometry,
    count: Int,
    outer: Float,
    length: Float,
    thickness: Float,
    color: Color,
) {
    repeat(count) { index ->
        val fraction = index / count.toFloat()
        drawLine(
            color = color,
            start = geometry.pointOf(fraction = fraction, center = center, radius = outer - length),
            end = geometry.pointOf(fraction = fraction, center = center, radius = outer),
            strokeWidth = thickness,
            cap = StrokeCap.Butt,
        )
    }
}
