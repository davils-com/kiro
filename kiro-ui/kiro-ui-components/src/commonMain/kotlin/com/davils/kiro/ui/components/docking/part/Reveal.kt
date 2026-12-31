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

package com.davils.kiro.ui.components.docking.part

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue

@Stable
internal class Reveal(isOpen: Boolean) {
    private val shown = Animatable(shareOf(isOpen))

    val isShown: Boolean by derivedStateOf { shown.value > 0f }
    val fraction: Float get() = shown.value.coerceIn(minimumValue = 0f, maximumValue = 1f)

    suspend fun follow(isOpen: Boolean, isAnimated: Boolean, animation: AnimationSpec<Float>) {
        val target = shareOf(isOpen)
        if (isAnimated) {
            val _ = shown.animateTo(targetValue = target, animationSpec = animation)
            return
        }
        shown.snapTo(target)
    }

    override fun toString(): String = "Reveal($fraction)"

    private companion object {
        private fun shareOf(isOpen: Boolean): Float = 1f.takeIf { isOpen } ?: 0f
    }
}
