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

package com.davils.kiro.ui.effects.ticker

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

internal class RollingReel {
    private val slots: MutableList<Animatable<Float, AnimationVector1D>> = mutableListOf()

    fun valueOf(slot: Int): Float = slots.getOrNull(slot)?.value ?: 0f

    fun fit(digits: List<Int>) {
        while (slots.size < digits.size) {
            val digit = digits[slots.size].coerceAtLeast(minimumValue = 0)
            slots += Animatable(initialValue = digit.toFloat())
        }
    }

    suspend fun rollTo(digits: List<Int>, spec: AnimationSpec<Float>) {
        coroutineScope {
            digits.forEachIndexed { slot, digit ->
                if (digit != NO_DIGIT) launch { roll(slot = slot, digit = digit, spec = spec) }
            }
        }
    }

    private suspend fun roll(slot: Int, digit: Int, spec: AnimationSpec<Float>) {
        slots[slot].animateTo(targetValue = digit.toFloat(), animationSpec = spec)
    }
}
