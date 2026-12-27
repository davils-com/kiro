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

package com.davils.kiro.ui.core.layout.internal

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.unit.Constraints
import com.davils.kiro.ui.core.layout.fittingConstraints

internal class NaturalSizeNode(private var size: IntrinsicSize, private var isWidth: Boolean) :
    Modifier.Node(),
    LayoutModifierNode {
    fun update(size: IntrinsicSize, isWidth: Boolean) {
        this.size = size
        this.isWidth = isWidth
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(contentOf(measurable = measurable, constraints = constraints))
        return layout(width = placeable.width, height = placeable.height) { placeable.placeRelative(x = 0, y = 0) }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int): Int =
        measurable.takeIf { isWidth }?.widthAt(height) ?: measurable.minIntrinsicWidth(height)

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int): Int =
        measurable.takeIf { isWidth }?.widthAt(height) ?: measurable.maxIntrinsicWidth(height)

    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int): Int =
        measurable.takeUnless { isWidth }?.heightAt(width) ?: measurable.minIntrinsicHeight(width)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int): Int =
        measurable.takeUnless { isWidth }?.heightAt(width) ?: measurable.maxIntrinsicHeight(width)

    private fun contentOf(measurable: Measurable, constraints: Constraints): Constraints {
        if (isWidth) return withWidthOf(measurable = measurable, constraints = constraints)
        return withHeightOf(measurable = measurable, constraints = constraints)
    }

    private fun withWidthOf(measurable: Measurable, constraints: Constraints): Constraints {
        if (constraints.hasFixedWidth) return constraints
        val width = measurable
            .widthAt(constraints.maxHeight)
            .coerceIn(minimumValue = constraints.minWidth, maximumValue = constraints.maxWidth)
        return fittingConstraints(
            minWidth = width,
            maxWidth = width,
            minHeight = constraints.minHeight,
            maxHeight = constraints.maxHeight,
        )
    }

    private fun withHeightOf(measurable: Measurable, constraints: Constraints): Constraints {
        if (constraints.hasFixedHeight) return constraints
        val height = measurable
            .heightAt(constraints.maxWidth)
            .coerceIn(minimumValue = constraints.minHeight, maximumValue = constraints.maxHeight)
        return fittingConstraints(
            minWidth = constraints.minWidth,
            maxWidth = constraints.maxWidth,
            minHeight = height,
            maxHeight = height,
        )
    }

    private fun IntrinsicMeasurable.widthAt(height: Int): Int = when (size) {
        IntrinsicSize.Min -> fitting(minIntrinsicWidth(height))
        IntrinsicSize.Max -> fitting(maxIntrinsicWidth(height))
    }

    private fun IntrinsicMeasurable.heightAt(width: Int): Int = when (size) {
        IntrinsicSize.Min -> fitting(minIntrinsicHeight(width))
        IntrinsicSize.Max -> fitting(maxIntrinsicHeight(width))
    }

    private fun fitting(length: Int): Int = fittingConstraints(minWidth = length).minWidth
}
