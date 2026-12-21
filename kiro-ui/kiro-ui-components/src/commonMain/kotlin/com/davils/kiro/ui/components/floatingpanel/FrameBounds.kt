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

package com.davils.kiro.ui.components.floatingpanel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size

internal class FrameBounds(private val area: Size, private val min: Size, private val max: Size) {
    fun fit(frame: Rect): Rect {
        val width = capped(value = frame.width, min = min.width, cap = minOf(a = max.width, b = area.width))
        val height = capped(value = frame.height, min = min.height, cap = minOf(a = max.height, b = area.height))
        return place(offset = frame.topLeft, size = Size(width = width, height = height))
    }

    fun place(offset: Offset, size: Size): Rect {
        val left = offset.x.coerceIn(minimumValue = 0f, maximumValue = maxOf(a = area.width - size.width, b = 0f))
        val top = offset.y.coerceIn(minimumValue = 0f, maximumValue = maxOf(a = area.height - size.height, b = 0f))
        return Rect(offset = Offset(x = left, y = top), size = size)
    }

    fun resize(frame: Rect, edge: ResizeEdge, delta: Offset): Rect {
        val columns = stretched(
            span = frame.left..frame.right,
            factor = edge.horizontal,
            delta = delta.x,
            limits = Stretch(min = min.width, max = max.width, room = area.width),
        )
        val rows = stretched(
            span = frame.top..frame.bottom,
            factor = edge.vertical,
            delta = delta.y,
            limits = Stretch(min = min.height, max = max.height, room = area.height),
        )
        return Rect(left = columns.start, top = rows.start, right = columns.endInclusive, bottom = rows.endInclusive)
    }

    fun filled(frame: Rect): Rect {
        val width = area.width.takeIf(Float::isFinite) ?: frame.width
        val height = area.height.takeIf(Float::isFinite) ?: frame.height
        return Rect(offset = Offset.Zero, size = Size(width = width, height = height))
    }

    private fun stretched(
        span: ClosedFloatingPointRange<Float>,
        factor: Int,
        delta: Float,
        limits: Stretch,
    ): ClosedFloatingPointRange<Float> {
        val length = span.endInclusive - span.start
        val room = (limits.room - span.start).takeIf { factor > 0 } ?: span.endInclusive
        val grown = capped(value = length + delta * factor, min = limits.min, cap = minOf(a = limits.max, b = room))
        val forward = span.start..span.start + grown
        val backward = span.endInclusive - grown..span.endInclusive
        val moved = forward.takeIf { factor > 0 } ?: backward
        return span.takeIf { factor == 0 } ?: moved
    }

    private fun capped(value: Float, min: Float, cap: Float): Float =
        minOf(a = maxOf(a = value, b = min), b = maxOf(a = cap, b = 0f))
}
