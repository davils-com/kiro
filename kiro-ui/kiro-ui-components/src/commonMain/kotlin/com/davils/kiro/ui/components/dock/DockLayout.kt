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

package com.davils.kiro.ui.components.dock

import androidx.compose.runtime.MutableFloatState
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints

internal class DockLayout(
    private val resting: Int,
    private val cross: Int,
    private val gap: Int,
    private val spread: MutableFloatState,
) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val placeables = measurables.map { measurable -> measurable.measure(Constraints()) }
        val gaps = gap * (placeables.size - 1).coerceAtLeast(minimumValue = 0)
        val grown = placeables.sumOf { placeable -> placeable.width } + gaps
        spread.floatValue = (grown - resting).toFloat()
        var offset = (resting - grown) / 2
        return layout(width = resting, height = cross) {
            placeables.forEach { placeable ->
                placeable.placeRelative(x = offset, y = cross - placeable.height)
                offset += placeable.width + gap
            }
        }
    }
}
