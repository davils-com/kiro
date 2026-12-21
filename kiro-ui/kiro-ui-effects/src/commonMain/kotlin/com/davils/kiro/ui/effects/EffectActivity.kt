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

package com.davils.kiro.ui.effects

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class EffectActivity {
    var isVisible: Boolean by mutableStateOf(true)

    var isHovered: Boolean by mutableStateOf(false)

    var isFocused: Boolean by mutableStateOf(false)

    val isEngaged: Boolean
        get() = isHovered || isFocused

    fun isRunning(isPlaying: Boolean, isReduced: Boolean, isRestedWhenEngaged: Boolean): Boolean {
        val isRested = isRestedWhenEngaged && isEngaged
        return isPlaying && !isReduced && isVisible && !isRested
    }
}
