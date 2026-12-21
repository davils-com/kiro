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

package com.davils.kiro.ui.effects.marquee

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.effects.EffectClock

@Composable
internal fun MarqueeTrack(
    clock: EffectClock,
    direction: MarqueeDirection,
    style: MarqueeStyle,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val travel = remember { MarqueeTravel() }
    val isVertical = direction.orientation == Orientation.Vertical
    val isMirrored = !isVertical && LocalLayoutDirection.current == LayoutDirection.Rtl
    val isForward = direction.isReversed == isMirrored
    val moving = Modifier.graphicsLayer {
        val shift = travel.shiftOf(nanos = clock.nanos, speed = style.speed.toPx(), isForward = isForward)
        translationX = shift.takeUnless { isVertical } ?: 0f
        translationY = shift.takeIf { isVertical } ?: 0f
    }
    Layout(
        content = { Box(modifier = moving) { content() } },
        modifier = modifier.then(
            Modifier
                .clipToBounds()
                .drawWithContent { drawCopies(travel = travel, isVertical = isVertical) },
        ),
        measurePolicy = remember(travel, isVertical, style.gap) {
            marqueePolicy(travel = travel, isVertical = isVertical, style = style)
        },
    )
}

private fun ContentDrawScope.drawCopies(travel: MarqueeTravel, isVertical: Boolean) {
    repeat(travel.copies) { copy ->
        val shift = copy * travel.extent
        translate(left = shift.takeUnless { isVertical } ?: 0f, top = shift.takeIf { isVertical } ?: 0f) {
            this@drawCopies.drawContent()
        }
    }
}

private fun marqueePolicy(travel: MarqueeTravel, isVertical: Boolean, style: MarqueeStyle): MeasurePolicy =
    MeasurePolicy { measurables, constraints ->
        val loose = looseOf(constraints = constraints, isVertical = isVertical)
        val placeables = measurables.map { measurable -> measurable.measure(loose) }
        val content = placeables.firstOrNull()
        val width = widthOf(constraints = constraints, content = content, isVertical = isVertical)
        val height = heightOf(constraints = constraints, content = content, isVertical = isVertical)
        travel.extent = lengthOf(content = content, isVertical = isVertical) + style.gap.toPx()
        travel.container = (height.takeIf { isVertical } ?: width).toFloat()
        layout(width = width, height = height) { content?.place(x = 0, y = 0) }
    }

private fun lengthOf(content: Placeable?, isVertical: Boolean): Int {
    if (content == null) return 0
    return content.height.takeIf { isVertical } ?: content.width
}

private fun looseOf(constraints: Constraints, isVertical: Boolean): Constraints {
    if (isVertical) return constraints.copy(minWidth = 0, minHeight = 0, maxHeight = Constraints.Infinity)
    return constraints.copy(minWidth = 0, minHeight = 0, maxWidth = Constraints.Infinity)
}

private fun widthOf(constraints: Constraints, content: Placeable?, isVertical: Boolean): Int {
    val wanted = content?.width ?: 0
    if (!isVertical && constraints.hasBoundedWidth) return constraints.maxWidth
    return constraints.constrainWidth(wanted)
}

private fun heightOf(constraints: Constraints, content: Placeable?, isVertical: Boolean): Int {
    val wanted = content?.height ?: 0
    if (isVertical && constraints.hasBoundedHeight) return constraints.maxHeight
    return constraints.constrainHeight(wanted)
}
