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

package com.davils.kiro.platform.audio.signal.internal

internal class Fader(private val channels: Int, sampleRate: Int) {
    private val step = STEPS / sampleRate
    private var level = 0f

    fun process(samples: FloatArray, target: Float) {
        for (start in samples.indices step channels) {
            level += (target - level).coerceIn(minimumValue = -step, maximumValue = step)
            for (channel in 0..<channels) samples[start + channel] *= level
        }
    }

    private companion object {
        const val STEPS: Float = 100f
    }
}
