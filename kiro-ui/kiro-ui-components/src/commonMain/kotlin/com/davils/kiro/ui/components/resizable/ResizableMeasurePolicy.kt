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

package com.davils.kiro.ui.components.resizable

import androidx.compose.runtime.State
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.Orientation
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val TOTAL: Float = 100f

internal class ResizableMeasurePolicy(
    private val sizes: State<List<Float>>,
    private val orientation: Orientation,
    private val thickness: Dp,
    private val reveals: List<(() -> Float)?>,
    private val kept: KeptContent,
) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val handle = thickness.roundToPx()
        val isHorizontal = orientation == Orientation.Horizontal
        val length = width.takeIf { isHorizontal } ?: height
        val cross = height.takeIf { isHorizontal } ?: width
        val shown = sizes.value
        val available = maxOf(a = length - handle * (shown.size - 1), b = 0)
        val whole = lengthsOf(sizes = shown, available = available)
        val lengths = lengthsOf(sizes = revealedOf(shown), available = available)
        val contents = contentsOf(measurables = measurables, isWidth = isHorizontal) { cross }
        kept.onMeasure(contents.map { content -> content * TOTAL / maxOf(a = available, b = 1) })
        val placeables = measurables.mapIndexed { index, measurable ->
            val panel = (index / 2).takeIf { index % 2 == 0 }
            val main = panel?.let { place -> lengths[place] } ?: handle
            val most = panel?.let { place -> whole[place].takeIf { reveals[place] != null } } ?: main
            measurable.measure(roomOf(isHorizontal = isHorizontal, main = main, most = most, cross = cross))
        }
        val offsets = placeables.runningFold(0) { offset, placeable -> offset + mainOf(placeable, isHorizontal) }
        return layout(width, height) {
            placeables.forEachIndexed { index, placeable ->
                val offset = offsets[index]
                placeable.placeRelative(
                    x = offset.takeIf { isHorizontal } ?: 0,
                    y = offset.takeUnless { isHorizontal } ?: 0,
                    zIndex = (index % 2).toFloat(),
                )
            }
        }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int): Int =
        leastOf(measurables = measurables, isWidth = true, cross = height)

    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurables: List<IntrinsicMeasurable>, width: Int): Int =
        leastOf(measurables = measurables, isWidth = false, cross = width)

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int): Int =
        leastOf(measurables = measurables, isWidth = true, cross = height)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurables: List<IntrinsicMeasurable>, width: Int): Int =
        leastOf(measurables = measurables, isWidth = false, cross = width)

    private fun Density.leastOf(measurables: List<IntrinsicMeasurable>, isWidth: Boolean, cross: Int): Int {
        val handles = thickness.roundToPx() * (sizes.value.size - 1)
        val isAlong = isWidth == (orientation == Orientation.Horizontal)
        if (isAlong) return contentsOf(measurables, isWidth) { cross }.sum() + handles
        val lengths = lengthsOf(sizes = sizes.value, available = maxOf(a = cross - handles, b = 0))
        val isBounded = cross != Constraints.Infinity
        val contents = plainOf(measurables, isWidth) { index -> lengths[index].takeIf { isBounded } ?: cross }
        return contents.maxOrNull() ?: 0
    }

    private fun contentsOf(measurables: List<IntrinsicMeasurable>, isWidth: Boolean, crossOf: (Int) -> Int): List<Int> {
        val plain = plainOf(measurables, isWidth, crossOf)
        return plain.map { content -> ceil(content * (1 + kept.margin * 2)).toInt() }
    }

    private fun plainOf(measurables: List<IntrinsicMeasurable>, isWidth: Boolean, crossOf: (Int) -> Int): List<Int> =
        kept.panels.mapIndexed { index, isKept ->
            val panel = measurables[index * 2].takeIf { isKept }
            panel?.let { content -> leastOf(content = content, isWidth = isWidth, cross = crossOf(index)) } ?: 0
        }

    private fun leastOf(content: IntrinsicMeasurable, isWidth: Boolean, cross: Int): Int {
        if (isWidth) return content.minIntrinsicWidth(cross)
        return content.minIntrinsicHeight(cross)
    }

    private fun lengthsOf(sizes: List<Float>, available: Int): List<Int> {
        val ends = sizes
            .runningFold(
                0f,
            ) { total, size -> total + size }
            .map { end -> (end / TOTAL * available).roundToInt() }
        return ends.zipWithNext { start, end -> end - start }
    }

    private fun revealedOf(sizes: List<Float>): List<Float> {
        val fractions = reveals.map { reveal -> reveal?.invoke() ?: 1f }
        if (fractions.all { fraction -> fraction >= 1f }) return sizes
        val fixed = sizes.indices.filter { index -> reveals[index] == null }
        val growing = fixed.ifEmpty { sizes.indices.filter { index -> fractions[index] >= 1f } }.toSet()
        val taken = sizes.indices.filterNot(growing::contains).map { index -> sizes[index] * fractions[index] }
        val held = growing.map { index -> sizes[index] }
        val growth = (TOTAL - taken.sum()) / maxOf(a = held.sum(), b = 1f)
        return sizes.mapIndexed { index, size -> size * (growth.takeIf { index in growing } ?: fractions[index]) }
    }

    private fun roomOf(isHorizontal: Boolean, main: Int, most: Int, cross: Int): Constraints {
        val along = maxOf(a = main, b = most)
        if (isHorizontal) return Constraints(minWidth = main, maxWidth = along, minHeight = cross, maxHeight = cross)
        return Constraints(minWidth = cross, maxWidth = cross, minHeight = main, maxHeight = along)
    }

    private fun mainOf(placeable: Placeable, isHorizontal: Boolean): Int {
        if (isHorizontal) return placeable.width
        return placeable.height
    }
}
