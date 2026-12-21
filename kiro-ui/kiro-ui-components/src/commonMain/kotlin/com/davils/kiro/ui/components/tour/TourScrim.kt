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

package com.davils.kiro.ui.components.tour

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.snap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
internal fun animatedCutout(target: Rect?, animation: AnimationSpec<Rect>): Rect? {
    val hole = remember { Animatable(initialValue = target ?: Rect.Zero, typeConverter = Rect.VectorConverter) }
    val wasShown = remember { mutableStateOf(target != null) }
    LaunchedEffect(target) {
        val motion = animation.takeIf { wasShown.value } ?: snap()
        wasShown.value = target != null
        target?.let { next -> hole.animateTo(targetValue = next, animationSpec = motion) }
    }
    return hole.value.takeIf { target != null && wasShown.value }
}

internal fun Modifier.tourScrim(hole: Rect?, style: TourStyle): Modifier = drawBehind {
    val page = Path()
    page.fillType = PathFillType.EvenOdd
    page.addRect(Rect(offset = Offset.Zero, size = size))
    val cutout = hole?.let { rect -> RoundRect(rect = rect, cornerRadius = CornerRadius(style.cutoutRadius.toPx())) }
    cutout?.let(page::addRoundRect)
    drawPath(path = page, color = style.scrim)
    cutout?.let { edge -> drawEdge(edge = edge, style = style) }
}

private fun DrawScope.drawEdge(edge: RoundRect, style: TourStyle) {
    drawRoundRect(
        color = style.cutoutBorder.color,
        topLeft = Offset(x = edge.left, y = edge.top),
        size = Size(width = edge.width, height = edge.height),
        cornerRadius = edge.topLeftCornerRadius,
        style = Stroke(width = style.cutoutBorder.width.toPx()),
    )
}
