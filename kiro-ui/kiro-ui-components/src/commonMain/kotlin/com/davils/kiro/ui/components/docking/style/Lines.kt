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
package com.davils.kiro.ui.components.docking.style

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.core.style.Border

internal fun Modifier.lineBelow(line: Border): Modifier = drawWithContent {
    drawContent()
    val width = line.width.toPx()
    drawRect(
        color = line.color,
        topLeft = Offset(x = 0f, y = size.height - width),
        size = Size(width = size.width, height = width),
    )
}

internal fun Modifier.lineTowardsArea(line: Border, edge: DockEdge, isReversed: Boolean): Modifier = drawWithContent {
    drawContent()
    val width = line.width.toPx()
    val isStart = edge == DockEdge.Start
    val isRight = isStart != isReversed
    val far = (size.width - width).takeIf { isRight } ?: 0f
    val left = far.takeIf { edge != DockEdge.Bottom } ?: 0f
    val extent = Size(width = size.width, height = width).takeIf { edge == DockEdge.Bottom }
    drawRect(
        color = line.color,
        topLeft = Offset(x = left, y = 0f),
        size = extent ?: Size(width = width, height = size.height),
    )
}
