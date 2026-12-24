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
import androidx.compose.ui.geometry.Size

internal class Picture private constructor(val origin: Offset, val size: Size, val marks: List<Mark>) {
    companion object {
        fun of(marks: List<Mark>, margin: Float): Picture {
            val bounds = marks.mapNotNull(::boundsOf).ifEmpty { listOf(Rect.Zero) }
            val area = Rect(
                left = bounds.minOf(Rect::left),
                top = bounds.minOf(Rect::top),
                right = bounds.maxOf(Rect::right),
                bottom = bounds.maxOf(Rect::bottom),
            ).inflate(margin)
            return Picture(origin = area.topLeft, size = area.size, marks = marks)
        }

        private fun boundsOf(mark: Mark): Rect? = when (mark) {
            is Mark.Shape -> mark.bounds
            is Mark.Text -> mark.place
            is Mark.Line -> boundsOf(mark.points)
        }

        private fun boundsOf(points: List<Offset>): Rect? {
            if (points.isEmpty()) return null
            val across = points.map { point -> point.x }
            val along = points.map { point -> point.y }
            return Rect(left = across.min(), top = along.min(), right = across.max(), bottom = along.max())
        }
    }
}
