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

package com.davils.kiro.ui.effects.tiltcard

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize

internal fun tiltFractionOf(position: Offset, size: IntSize): Offset {
    if (size.width <= 0 || size.height <= 0) return Offset.Zero
    val x = position.x / size.width * 2f - 1f
    val y = position.y / size.height * 2f - 1f
    val limitedX = x.coerceIn(minimumValue = -1f, maximumValue = 1f)
    return Offset(x = limitedX, y = y.coerceIn(minimumValue = -1f, maximumValue = 1f))
}
