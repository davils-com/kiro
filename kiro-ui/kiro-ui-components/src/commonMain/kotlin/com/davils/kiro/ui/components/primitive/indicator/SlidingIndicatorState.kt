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

package com.davils.kiro.ui.components.primitive.indicator

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Stable
internal class SlidingIndicatorState {
    val start: Animatable<Float, AnimationVector1D> = Animatable(initialValue = 0f)

    val end: Animatable<Float, AnimationVector1D> = Animatable(initialValue = 0f)

    var isPlaced: Boolean by mutableStateOf(false)
        private set

    suspend fun moveTo(target: IndicatorEdges, leading: AnimationSpec<Float>, trailing: AnimationSpec<Float>) {
        if (!isPlaced) {
            start.snapTo(targetValue = target.start.toFloat())
            end.snapTo(targetValue = target.end.toFloat())
            isPlaced = true
            return
        }
        val isForward = target.start > start.targetValue
        coroutineScope {
            launch { start.animateTo(target.start.toFloat(), trailing.takeIf { isForward } ?: leading) }
            launch { end.animateTo(target.end.toFloat(), leading.takeIf { isForward } ?: trailing) }
        }
    }
}
