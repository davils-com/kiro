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

package com.davils.kiro.ui.media.imagezoom

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified

internal fun aspectOf(intrinsic: Size, origin: Rect): Float {
    val isKnown = intrinsic.isSpecified && intrinsic.width > 0f && intrinsic.height > 0f
    if (isKnown) return intrinsic.width / intrinsic.height
    return (origin.width / origin.height).takeIf { origin.height > 0f && origin.width > 0f } ?: 1f
}

internal fun fittedIn(window: Size, margin: Float, aspect: Float): Rect {
    val room = Size(
        width = (window.width - margin * 2f).coerceAtLeast(0f),
        height = (window.height - margin * 2f).coerceAtLeast(0f),
    )
    val width = minOf(a = room.width, b = room.height * aspect)
    val size = Size(width = width, height = width / aspect)
    val corner = Offset(x = (window.width - size.width) / 2f, y = (window.height - size.height) / 2f)
    return Rect(offset = corner, size = size)
}
