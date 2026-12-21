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

package com.davils.kiro.ui.map

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

private const val HEIGHT: Float = 1.4f
private const val NECK: Float = 0.7f
private const val EYE: Float = 0.35f

@Composable
internal fun MapPin(style: MapStyle) {
    val pin = Modifier
        .size(width = style.markerSize, height = style.markerSize * HEIGHT)
        .drawWithCache {
            val radius = size.width / 2f
            val head = Offset(x = radius, y = radius)
            val outline = Path()
            outline.addOval(Rect(center = head, radius = radius))
            outline.moveTo(x = radius - radius * NECK, y = radius + radius * NECK)
            outline.lineTo(x = radius, y = size.height)
            outline.lineTo(x = radius + radius * NECK, y = radius + radius * NECK)
            outline.close()
            val ring = Stroke(width = style.markerRing.width.toPx())
            onDrawBehind {
                drawPath(path = outline, color = style.markerRing.color, style = ring)
                drawPath(path = outline, color = style.markerColor)
                drawCircle(color = style.markerRing.color, radius = radius * EYE, center = head)
            }
        }
    Spacer(modifier = pin)
}
