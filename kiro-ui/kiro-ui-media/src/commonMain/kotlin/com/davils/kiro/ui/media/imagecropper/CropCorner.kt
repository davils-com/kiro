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

internal enum class CropCorner(val isLeft: Boolean, val isTop: Boolean) {
    TopLeft(isLeft = true, isTop = true),
    TopRight(isLeft = false, isTop = true),
    BottomLeft(isLeft = true, isTop = false),
    BottomRight(isLeft = false, isTop = false),
    ;

    fun of(rect: Rect): Offset = Offset(
        x = rect.left.takeIf { isLeft } ?: rect.right,
        y = rect.top.takeIf { isTop } ?: rect.bottom,
    )

    fun oppositeOf(rect: Rect): Offset = Offset(
        x = rect.right.takeIf { isLeft } ?: rect.left,
        y = rect.bottom.takeIf { isTop } ?: rect.top,
    )

    companion object {
        fun near(point: Offset, rect: Rect, reach: Float): CropCorner? {
            fun distance(corner: CropCorner): Float = (corner.of(rect) - point).getDistance()
            return entries
                .filter { corner -> distance(corner) <= reach }
                .minByOrNull { corner -> distance(corner) }
        }
    }
}
