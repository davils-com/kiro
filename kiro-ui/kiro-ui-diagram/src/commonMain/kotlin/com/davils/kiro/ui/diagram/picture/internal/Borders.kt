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

package com.davils.kiro.ui.diagram.picture.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.davils.kiro.ui.diagram.model.internal.NodeShape

internal object Borders {
    fun clipped(points: List<Offset>, shape: NodeShape, bounds: Rect): List<Offset> {
        val outline = Outlines.of(shape = shape, bounds = bounds)
        val outside = points.indexOfFirst { point -> !bounds.contains(point) }
        if (outside <= 0) return points
        val from = points[outside - 1]
        val to = points[outside]
        val hits = outline.indices.mapNotNull { index ->
            val next = outline[(index + 1) % outline.size]
            crossing(from = from, to = to, start = outline[index], end = next)
        }
        val border = hits.maxOrNull()?.let { part -> from + (to - from) * part } ?: from
        return listOf(border) + points.drop(outside)
    }

    private fun crossing(from: Offset, to: Offset, start: Offset, end: Offset): Float? {
        val way = to - from
        val side = end - start
        val area = way.x * side.y - way.y * side.x
        val gap = start - from
        val along = (gap.x * side.y - gap.y * side.x) / area
        val across = (gap.x * way.y - gap.y * way.x) / area
        val isHit = area != 0f && along in 0f..1f && across in 0f..1f
        return along.takeIf { isHit }
    }
}
