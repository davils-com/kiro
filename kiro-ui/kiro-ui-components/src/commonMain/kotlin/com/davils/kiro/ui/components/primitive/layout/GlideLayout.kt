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

package com.davils.kiro.ui.components.primitive.layout

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.layout.fittingConstraints

internal class GlideLayout(
    private val state: GlideState,
    private val gap: Dp,
    private val motion: AnimationSpec<Float>,
) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val widest = measurables.maxOfOrNull { measurable -> measurable.maxIntrinsicWidth(Constraints.Infinity) } ?: 0
        val width = constraints.maxWidth
            .takeIf { constraints.hasFixedWidth }
            ?: widest.coerceIn(minimumValue = constraints.minWidth, maximumValue = constraints.maxWidth)
        val row = fittingConstraints(minWidth = width, maxWidth = width)
        val placeables = measurables.map { measurable -> measurable.measure(row) }
        val spacing = gap.roundToPx()
        var top = 0
        val slots = measurables.mapIndexed { index, measurable ->
            val slot = GlideSlot(key = measurable.layoutId ?: index, top = top, height = placeables[index].height)
            top = slot.bottom + spacing
            slot
        }
        state.settle(slots)
        val height = (slots.lastOrNull()?.bottom ?: 0).coerceIn(
            minimumValue = constraints.minHeight,
            maximumValue = constraints.maxHeight,
        )
        return layout(width = width, height = height) {
            slots.forEachIndexed { index, slot ->
                val isHeld = slot.key == state.held
                placeables[index].placeRelative(
                    x = 0,
                    y = state.topOf(key = slot.key, top = slot.top, motion = motion),
                    zIndex = 1f.takeIf { isHeld } ?: 0f,
                )
            }
        }
    }
}
