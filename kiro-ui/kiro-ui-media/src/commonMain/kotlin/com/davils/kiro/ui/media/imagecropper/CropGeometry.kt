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

package com.davils.kiro.ui.media.imagecropper

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import kotlin.math.abs

internal class CropGeometry(private val ratio: Float?, private val least: Size) {
    fun fitted(rect: Rect): Rect {
        val width = rect.width.within(least = least.width, most = 1f)
        val height = rect.height.within(least = least.height, most = 1f)
        val size = ratio?.let { proportion -> inRatio(width = minOf(a = width, b = height * proportion)) }
            ?: Size(width = width, height = height)
        return inside(around(center = rect.center, size = size))
    }

    fun moved(rect: Rect, delta: Offset): Rect = inside(fitted(rect).translate(delta))

    fun scaled(rect: Rect, delta: Float): Rect {
        val start = fitted(rect)
        val width = (start.width + delta).within(least = least.width, most = 1f)
        val height = (start.height * width / start.width).within(least = least.height, most = 1f)
        val fitting = ratio?.let { proportion -> minOf(a = width, b = height * proportion) }
        val size = fitting?.let { wide -> inRatio(width = wide) } ?: Size(width = width, height = height)
        return inside(around(center = start.center, size = size))
    }

    fun resized(rect: Rect, corner: CropCorner, point: Offset): Rect {
        val anchor = corner.oppositeOf(fitted(rect))
        val room = Size(
            width = anchor.x.takeIf { corner.isLeft } ?: 1f - anchor.x,
            height = anchor.y.takeIf { corner.isTop } ?: 1f - anchor.y,
        )
        val width = abs(point.x - anchor.x).within(least = least.width, most = room.width)
        val height = abs(point.y - anchor.y).within(least = least.height, most = room.height)
        val size = ratio?.let { proportion -> pulled(width = width, height = height, room = room, ratio = proportion) }
            ?: Size(width = width, height = height)
        val left = (anchor.x - size.width).takeIf { corner.isLeft } ?: anchor.x
        val top = (anchor.y - size.height).takeIf { corner.isTop } ?: anchor.y
        return Rect(offset = Offset(x = left, y = top), size = size)
    }

    private fun inRatio(width: Float): Size = Size(width = width, height = width / requireNotNull(ratio))

    private fun pulled(width: Float, height: Float, room: Size, ratio: Float): Size {
        val wanted = maxOf(a = width, b = height * ratio)
        val allowed = minOf(a = wanted, b = minOf(a = room.width, b = room.height * ratio))
        return Size(width = allowed, height = allowed / ratio)
    }

    private fun inside(rect: Rect): Rect {
        val left = rect.left.coerceIn(minimumValue = 0f, maximumValue = (1f - rect.width).coerceAtLeast(0f))
        val top = rect.top.coerceIn(minimumValue = 0f, maximumValue = (1f - rect.height).coerceAtLeast(0f))
        return Rect(offset = Offset(x = left, y = top), size = rect.size)
    }
}

internal fun pictureIn(area: Size, intrinsic: Size): Rect {
    val isKnown = intrinsic.isSpecified && intrinsic.width > 0f && intrinsic.height > 0f
    val scale = minOf(a = area.width / intrinsic.width, b = area.height / intrinsic.height).takeIf { isKnown }
    val size = scale?.let { factor -> intrinsic * factor } ?: area
    val corner = Offset(x = (area.width - size.width) / 2f, y = (area.height - size.height) / 2f)
    return Rect(offset = corner, size = size)
}

internal fun fractionRatio(aspectRatio: Float?, picture: Rect): Float? =
    aspectRatio?.takeIf { picture.width > 0f && picture.height > 0f }?.times(picture.height / picture.width)

private fun Float.within(least: Float, most: Float): Float = coerceAtLeast(least).coerceAtMost(most)

private fun around(center: Offset, size: Size): Rect =
    Rect(offset = Offset(x = center.x - size.width / 2f, y = center.y - size.height / 2f), size = size)
