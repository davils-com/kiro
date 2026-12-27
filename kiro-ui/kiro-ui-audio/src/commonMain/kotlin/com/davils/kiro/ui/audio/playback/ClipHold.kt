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

package com.davils.kiro.ui.audio.playback

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.audio.signal.AudioLevels

internal class ClipHold {
    private var clipped: Set<Int> by mutableStateOf(emptySet())

    fun take(levels: AudioLevels): AudioLevels {
        clipped = clipped + levels.channels.indices.filter { index -> levels.channels[index].isClipping }
        return levels
    }

    fun held(levels: AudioLevels): AudioLevels = AudioLevels(
        levels.channels.mapIndexed { index, level -> level.copy(isClipping = level.isClipping || index in clipped) },
    )

    fun reset() {
        clipped = emptySet()
    }
}
