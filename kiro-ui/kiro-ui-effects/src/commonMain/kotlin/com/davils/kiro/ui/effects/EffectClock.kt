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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue

private const val UNSET: Long = Long.MIN_VALUE
private const val LONGEST_FRAME: Long = 100_000_000L

@Stable
internal class EffectClock {
    private var last: Long = UNSET

    var nanos: Long by mutableLongStateOf(0L)
        private set

    fun frame(now: Long) {
        val previous = last
        last = now
        if (previous == UNSET) return
        advance(deltaNanos = now - previous)
    }

    fun advance(deltaNanos: Long) {
        nanos += deltaNanos.coerceIn(minimumValue = 0L, maximumValue = LONGEST_FRAME)
    }

    fun rest() {
        last = UNSET
    }

    fun restart() {
        nanos = 0L
    }
}
