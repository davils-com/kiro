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

package com.davils.kiro.ui.ai.canvas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.components.primitive.number.within

internal class Camera(val pan: Offset, val zoom: Float, private val minZoom: Float, private val maxZoom: Float) {
    fun toScreen(world: Offset): Offset = world * zoom + pan

    fun toWorld(screen: Offset): Offset = (screen - pan) / zoom

    fun panBy(delta: Offset): Camera = movedTo(pan = Offset(x = pan.x + delta.x, y = pan.y + delta.y), zoom = zoom)

    fun zoomAt(factor: Float, focus: Offset): Camera {
        val next = (zoom * factor).takeUnless(Float::isNaN)?.within(minZoom..maxZoom) ?: zoom
        val anchor = toWorld(focus)
        return movedTo(pan = focus - anchor * next, zoom = next)
    }

    fun fit(bounds: Rect, viewport: Size, padding: Float): Camera {
        val room = Size(width = viewport.width - padding * 2f, height = viewport.height - padding * 2f)
        val isFittable = !bounds.isEmpty && room.width > 0f && room.height > 0f
        if (!isFittable) return this
        val wanted = minOf(a = room.width / bounds.width, b = room.height / bounds.height)
        val next = wanted.within(minZoom..maxZoom)
        val middle = Offset(x = viewport.width / 2f, y = viewport.height / 2f)
        return movedTo(pan = middle - bounds.center * next, zoom = next)
    }

    fun reset(): Camera = movedTo(pan = Offset.Zero, zoom = 1f)

    private fun movedTo(pan: Offset, zoom: Float): Camera {
        val isPlace = pan.x.isFinite() && pan.y.isFinite() && zoom.isFinite()
        if (!isPlace) return this
        return Camera(pan = pan, zoom = zoom, minZoom = minZoom, maxZoom = maxZoom)
    }
}

internal fun boundsOf(positions: Map<String, Offset>, sizes: Map<String, IntSize>): Rect {
    val rects = positions.map { (id, position) ->
        val size = sizes[id] ?: IntSize.Zero
        Rect(offset = position, size = Size(width = size.width.toFloat(), height = size.height.toFloat()))
    }
    if (rects.isEmpty()) return Rect.Zero
    return Rect(
        left = rects.minOf { rect -> rect.left },
        top = rects.minOf { rect -> rect.top },
        right = rects.maxOf { rect -> rect.right },
        bottom = rects.maxOf { rect -> rect.bottom },
    )
}
