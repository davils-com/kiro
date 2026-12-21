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

package com.davils.kiro.ui.components.colorpicker

import androidx.compose.ui.input.key.Key

private const val STEP: Float = 0.01f

private val saturationKeys: Map<Key, Int> = mapOf(Key.DirectionRight to 1, Key.DirectionLeft to -1)

private val brightnessKeys: Map<Key, Int> = mapOf(Key.DirectionUp to 1, Key.DirectionDown to -1)

private val pageKeys: Map<Key, Int> = mapOf(Key.PageUp to 1, Key.PageDown to -1)

private val endKeys: Map<Key, Float> = mapOf(Key.MoveHome to 0f, Key.MoveEnd to 1f)

internal class ColorAreaKeys(private val largeSteps: Int) {
    fun target(key: Key, color: HsvColor, isLarge: Boolean): HsvColor? {
        val count = largeSteps.takeIf { isLarge } ?: 1
        val across = saturationKeys[key]?.times(count)
        val up = brightnessKeys[key]?.times(count) ?: pageKeys[key]?.times(largeSteps)
        val saturation = across?.let { steps -> moved(from = color.saturation, steps = steps) } ?: endKeys[key]
        val brightness = up?.let { steps -> moved(from = color.value, steps = steps) }
        val sideways = saturation?.let { next -> color.copy(saturation = next) }
        return sideways ?: brightness?.let { next -> color.copy(value = next) }
    }

    private fun moved(from: Float, steps: Int): Float {
        val next = from + steps * STEP
        return next.coerceIn(minimumValue = 0f, maximumValue = 1f)
    }
}
