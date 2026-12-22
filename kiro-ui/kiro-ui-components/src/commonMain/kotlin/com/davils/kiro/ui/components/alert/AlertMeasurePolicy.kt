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

package com.davils.kiro.ui.components.alert

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.unit.Constraints

internal data class AlertMeasurePolicy(private val style: AlertStyle) : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(measurables: List<List<Measurable>>, constraints: Constraints): MeasureResult {
        val [bodies, actions] = measurables
        val body = bodies.single()
        val side = style.horizontalPadding.roundToPx()
        val edge = style.verticalPadding.roundToPx()
        val inset = style.actionInset.roundToPx()
        val limit = constraints.copy(minWidth = 0, minHeight = 0, maxHeight = Constraints.Infinity)
        val action = actions.singleOrNull()?.measure(limit.reducedBy(inset * 2))
        val actionWidth = action?.width ?: 0
        val actionHeight = action?.height ?: 0
        val reserve = action?.let { placed -> placed.width + inset + style.actionGap.roundToPx() } ?: side
        val needed = minOf(a = style.contentMinWidth.roundToPx(), b = body.maxIntrinsicWidth(Constraints.Infinity))
        val isBeside = action == null || limit.reducedBy(side + reserve).maxWidth >= needed
        val end = reserve.takeIf { isBeside } ?: side
        val content = body.measure(limit.reducedBy(side + end))
        val actionTop = inset.takeIf { isBeside } ?: edge + content.height + inset
        val actionBottom = (actionTop + actionHeight + inset).takeIf { action != null } ?: 0
        val width = maxOf(a = side + content.width + end, b = actionWidth + inset * 2)
        val height = maxOf(a = edge * 2 + content.height, b = actionBottom)
        val space = constraints.constrain(width = width, height = height)
        return layout(width = space.first, height = space.second) {
            content.placeRelative(x = side, y = edge)
            action?.placeRelative(x = space.first - inset - actionWidth, y = actionTop)
        }
    }
}

private fun Constraints.reducedBy(width: Int): Constraints {
    if (!hasBoundedWidth) return this
    return copy(maxWidth = (maxWidth - width).coerceAtLeast(0))
}

private fun Constraints.constrain(width: Int, height: Int): Pair<Int, Int> =
    width.coerceIn(minimumValue = minWidth, maximumValue = maxWidth) to
        height.coerceIn(minimumValue = minHeight, maximumValue = maxHeight)
