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

package com.davils.kiro.ui.core.motion

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Checks whether something is seen in its window, so that its motion can rest while it is not.
 *
 * @param bounds the bounds of it in the window.
 * @param window the size of the window; one without an area counts as not known and hides nothing.
 * @return whether a part of [bounds] lies in the window.
 * @since 1.0.0
 */
@DavilsInternal
public fun isShown(bounds: Rect, window: IntSize): Boolean {
    val area = Rect(offset = Offset.Zero, size = window.toSize()).takeIf { window.width > 0 && window.height > 0 }
    val visible = bounds.intersect(area ?: bounds)
    return visible.width > 0f && visible.height > 0f
}
