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

import androidx.compose.runtime.MutableState
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.core.layout.fittingConstraints

internal class EdgeLayout(
    private val orientation: Orientation,
    private val gap: Dp,
    private val edges: MutableState<List<IndicatorEdges>>,
    private val stacked: MutableState<Boolean>? = null,
) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val gaps = gap.roundToPx() * (measurables.size - 1).coerceAtLeast(minimumValue = 0)
        val isStacked = isStacked(measurables = measurables, constraints = constraints, gaps = gaps)
        stacked?.value = isStacked
        return when (Orientation.Vertical.takeIf { isStacked } ?: orientation) {
            Orientation.Horizontal -> {
                val placeables = measureRow(measurables = measurables, constraints = constraints, gaps = gaps)
                val placed = place(lengths = placeables.map { part -> part.width })
                val width = placeables.sumOf { part -> part.width } + gaps
                layout(width = width, height = placeables.maxOfOrNull { part -> part.height } ?: 0) {
                    placeables.forEachIndexed { index, part -> part.placeRelative(x = placed[index].start, y = 0) }
                }
            }

            Orientation.Vertical -> {
                val placeables = measureColumn(measurables = measurables, constraints = constraints)
                val placed = place(lengths = placeables.map { part -> part.height })
                val height = placeables.sumOf { part -> part.height } + gaps
                layout(width = placeables.maxOfOrNull { part -> part.width } ?: 0, height = height) {
                    placeables.forEachIndexed { index, part -> part.placeRelative(x = 0, y = placed[index].start) }
                }
            }
        }
    }

    private fun isStacked(measurables: List<Measurable>, constraints: Constraints, gaps: Int): Boolean {
        val isRigid = stacked == null || orientation == Orientation.Vertical || constraints.hasFixedWidth
        if (isRigid) return false
        val wanted = measurables.sumOf { measurable -> measurable.maxIntrinsicWidth(Constraints.Infinity) } + gaps
        return wanted > constraints.maxWidth
    }

    private fun Density.place(lengths: List<Int>): List<IndicatorEdges> {
        val spacing = gap.roundToPx()
        var offset = 0
        val placed = lengths.map { length ->
            val start = offset
            offset += length + spacing
            IndicatorEdges(start = start, end = start + length)
        }
        edges.value = placed
        return placed
    }

    private fun measureRow(measurables: List<Measurable>, constraints: Constraints, gaps: Int): List<Placeable> {
        val height = measurables
            .maxOfOrNull { measurable -> measurable.minIntrinsicHeight(Constraints.Infinity) }
            ?.coerceIn(minimumValue = constraints.minHeight, maximumValue = constraints.maxHeight)
            ?: constraints.minHeight
        val room = (constraints.maxWidth - gaps).coerceAtLeast(minimumValue = 0)
        val share = (room / measurables.size.coerceAtLeast(minimumValue = 1))
            .takeIf { constraints.hasFixedWidth }
        val segment = fittingConstraints(
            minWidth = share ?: 0,
            maxWidth = share ?: Constraints.Infinity,
            minHeight = height,
            maxHeight = height,
        )
        return measurables.map { measurable -> measurable.measure(segment) }
    }

    private fun measureColumn(measurables: List<Measurable>, constraints: Constraints): List<Placeable> {
        val widest = measurables.maxOfOrNull { measurable -> measurable.maxIntrinsicWidth(Constraints.Infinity) } ?: 0
        val width = constraints.maxWidth
            .takeIf { constraints.hasFixedWidth }
            ?: widest.coerceIn(minimumValue = constraints.minWidth, maximumValue = constraints.maxWidth)
        val segment = fittingConstraints(minWidth = width, maxWidth = width)
        return measurables.map { measurable -> measurable.measure(segment) }
    }
}
