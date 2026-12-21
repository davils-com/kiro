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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.VectorConverter
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect

@Stable
internal class HighlightMotion {
    private val rect: Animatable<Rect, AnimationVector4D> = Animatable(
        initialValue = Rect.Zero,
        typeConverter = Rect.VectorConverter,
    )

    var isShown: Boolean by mutableStateOf(false)
        private set

    val value: Rect
        get() = rect.value

    suspend fun follow(target: Rect?, movement: AnimationSpec<Rect>) {
        if (target == null) {
            isShown = false
            return
        }
        if (isShown) {
            rect.animateTo(targetValue = target, animationSpec = movement)
            return
        }
        rect.snapTo(target)
        isShown = true
    }
}
