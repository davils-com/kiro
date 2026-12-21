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

package com.davils.kiro.ui.data

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth

internal class PairsMeasurePolicy(
    private val isStacked: Boolean,
    private val metrics: PairMetrics,
    private val count: Int,
) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val leads = (0 until count).map { index -> measurables[index * 2] }
        val values = (0 until count).map { index -> measurables[index * 2 + 1] }
        val dividers = measurables.drop(count * 2)
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val pairs = when (isStacked) {
            true -> stacked(leads = leads, values = values, constraints = loose)
            false -> beside(leads = leads, values = values, constraints = loose)
        }
        val width = constraints.constrainWidth(pairs.maxOfOrNull { pair -> pair.width } ?: 0)
        val line = metrics.line.roundToPx()
        val gap = metrics.rowGap.roundToPx() + line
        val lines = dividers.map { divider -> divider.measure(Constraints.fixed(width = width, height = line)) }
        val tops = pairs.runningFold(initial = 0) { top, pair -> top + pair.height + gap }
        val height = constraints.constrainHeight(maxOf(a = tops.last() - gap, b = 0))
        return layout(width = width, height = height) {
            pairs.forEachIndexed { index, pair -> pair.place(scope = this, top = tops[index]) }
            lines.forEachIndexed { index, divider ->
                divider.placeRelative(x = 0, y = tops[index + 1] - (gap + line) / 2)
            }
        }
    }

    private fun MeasureScope.beside(
        leads: List<Measurable>,
        values: List<Measurable>,
        constraints: Constraints,
    ): List<PairPlacement> {
        val gap = metrics.columnGap.roundToPx()
        val isBounded = constraints.hasBoundedWidth
        val widest = (constraints.maxWidth * metrics.leadFraction).toInt().takeIf { isBounded } ?: Constraints.Infinity
        val placed = leads.map { lead -> lead.measure(constraints.copy(maxWidth = widest)) }
        val least = minOf(a = metrics.leadWidth.roundToPx(), b = widest)
        val column = maxOf(a = least, b = placed.maxOfOrNull(Placeable::width) ?: 0)
        val rest = maxOf(a = constraints.maxWidth - column - gap, b = 0).takeIf { isBounded } ?: Constraints.Infinity
        return placed.mapIndexed { index, lead ->
            val value = values[index].measure(constraints.copy(maxWidth = rest))
            val height = maxOf(a = lead.height, b = value.height)
            PairPlacement(width = column + gap + value.width, height = height) { top ->
                lead.placeRelative(x = 0, y = top + aligned(size = lead.height, space = height))
                value.placeRelative(x = column + gap, y = top + aligned(size = value.height, space = height))
            }
        }
    }

    private fun MeasureScope.stacked(
        leads: List<Measurable>,
        values: List<Measurable>,
        constraints: Constraints,
    ): List<PairPlacement> {
        val gap = metrics.stackGap.roundToPx()
        return leads.mapIndexed { index, measurable ->
            val lead = measurable.measure(constraints)
            val value = values[index].measure(constraints)
            val width = maxOf(a = lead.width, b = value.width)
            PairPlacement(width = width, height = lead.height + gap + value.height) { top ->
                lead.placeRelative(x = 0, y = top)
                value.placeRelative(x = 0, y = top + lead.height + gap)
            }
        }
    }

    private fun aligned(size: Int, space: Int): Int = metrics.alignment.align(size = size, space = space)
}
