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

package com.davils.kiro.ui.components.primitive.indicator

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.isSpecified
import com.davils.kiro.ui.components.Orientation

@Composable
internal fun Modifier.slidingIndicator(
    target: IndicatorEdges?,
    orientation: Orientation,
    mark: IndicatorMark,
    leading: AnimationSpec<Float>,
    trailing: AnimationSpec<Float>,
): Modifier {
    val indicator = remember { SlidingIndicatorState() }
    LaunchedEffect(key1 = target, key2 = leading, key3 = trailing) {
        target?.let { edges -> indicator.moveTo(target = edges, leading = leading, trailing = trailing) }
    }
    if (target == null) return this
    return drawBehind {
        if (indicator.isPlaced) {
            val span = IndicatorSpan(start = indicator.start.value, end = indicator.end.value)
            val length = mark.length.takeIf { wanted -> wanted.isSpecified }
            drawMark(span = span.fitted(length = length?.toPx()), orientation = orientation, mark = mark)
        }
    }
}

private fun DrawScope.drawMark(span: IndicatorSpan, orientation: Orientation, mark: IndicatorMark) {
    val cross = when (orientation) {
        Orientation.Horizontal -> size.height
        Orientation.Vertical -> size.width
    }
    val thickness = mark.thickness.takeIf { length -> length.isSpecified }?.toPx() ?: cross
    val near = 0f.takeIf { mark.isLeading } ?: cross - thickness
    val isMirrored = layoutDirection == LayoutDirection.Rtl
    val area = when (orientation) {
        Orientation.Horizontal -> Size(width = span.length, height = thickness)
        Orientation.Vertical -> Size(width = thickness, height = span.length)
    }
    val far = size.width - near - thickness
    val origin = when (orientation) {
        Orientation.Horizontal -> Offset(x = (size.width - span.end).takeIf { isMirrored } ?: span.start, y = near)
        Orientation.Vertical -> Offset(x = far.takeIf { isMirrored } ?: near, y = span.start)
    }
    val outline = mark.shape.createOutline(size = area, layoutDirection = layoutDirection, density = this)
    val border = mark.border?.takeIf { edge -> edge.width.toPx() > 0f }
    translate(left = origin.x, top = origin.y) {
        drawOutline(outline = outline, color = mark.color)
        border?.let { edge ->
            drawOutline(outline = outline, color = edge.color, style = Stroke(width = edge.width.toPx()))
        }
    }
}
