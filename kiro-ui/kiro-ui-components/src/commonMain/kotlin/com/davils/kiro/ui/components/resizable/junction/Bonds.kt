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

package com.davils.kiro.ui.components.resizable.junction

import androidx.compose.ui.geometry.Rect

internal fun bondsOf(crossings: List<Crossing>): List<Bond> = crossings.flatMapIndexed { index, crossing ->
    crossings.drop(index + 1).mapNotNull { other -> bondOf(from = crossing, to = other) }
}

internal fun bondOf(from: Crossing, to: Crossing): Bond? {
    val isColumnShared = from.column.actions == to.column.actions
    val isRowShared = from.row.actions == to.row.actions
    val rows = rowsBondOf(from = from, to = to).takeIf { isColumnShared && !isRowShared }
    return rows ?: columnsBondOf(from = from, to = to).takeIf { isRowShared && !isColumnShared }
}

private fun rowsBondOf(from: Crossing, to: Crossing): Bond? {
    if (isOverlapping(first = widthOf(from.row.bounds), second = widthOf(to.row.bounds))) return null
    return Bond(line = from.row.actions, other = to.row.actions, distance = to.point.y - from.point.y)
}

private fun columnsBondOf(from: Crossing, to: Crossing): Bond? {
    if (isOverlapping(first = heightOf(from.column.bounds), second = heightOf(to.column.bounds))) return null
    return Bond(line = from.column.actions, other = to.column.actions, distance = to.point.x - from.point.x)
}

private fun widthOf(bounds: Rect): ClosedFloatingPointRange<Float> = bounds.left..bounds.right

private fun heightOf(bounds: Rect): ClosedFloatingPointRange<Float> = bounds.top..bounds.bottom

private fun isOverlapping(first: ClosedFloatingPointRange<Float>, second: ClosedFloatingPointRange<Float>): Boolean =
    first.start < second.endInclusive && second.start < first.endInclusive
