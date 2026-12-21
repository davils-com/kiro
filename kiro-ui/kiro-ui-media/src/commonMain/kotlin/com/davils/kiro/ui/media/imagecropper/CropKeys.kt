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
import androidx.compose.ui.input.key.Key

internal class CropKeys(private val geometry: CropGeometry, private val step: Float, private val largeStep: Float) {
    fun next(rect: Rect, key: Key, isShifted: Boolean): Rect? {
        val amount = largeStep.takeIf { isShifted } ?: step
        val moves = mapOf(
            Key.DirectionLeft to Offset(x = -amount, y = 0f),
            Key.DirectionRight to Offset(x = amount, y = 0f),
            Key.DirectionUp to Offset(x = 0f, y = -amount),
            Key.DirectionDown to Offset(x = 0f, y = amount),
        )
        val sizes = mapOf(
            Key.Plus to amount,
            Key.Equals to amount,
            Key.NumPadAdd to amount,
            Key.Minus to -amount,
            Key.NumPadSubtract to -amount,
        )
        val moved = moves[key]?.let { delta -> geometry.moved(rect = rect, delta = delta) }
        return moved ?: sizes[key]?.let { delta -> geometry.scaled(rect = rect, delta = delta) }
    }
}
