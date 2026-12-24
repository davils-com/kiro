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

import com.davils.kiro.platform.audio.AudioFormat

internal class FormatChange(from: AudioFormat, val to: AudioFormat) {
    private val isNarrowing = to.channels < from.channels
    private val mix = ChannelMix(from = from.channels, to = to.channels)
    private val resampler = Resampler(
        channels = minOf(a = from.channels, b = to.channels),
        from = from.sampleRate,
        to = to.sampleRate,
    ).takeIf { from.sampleRate != to.sampleRate }

    fun process(samples: FloatArray): FloatArray {
        val narrow = mix.process(samples).takeIf { isNarrowing } ?: samples
        return widened(resampler?.process(narrow) ?: narrow)
    }

    fun finish(): FloatArray = widened(resampler?.finish() ?: FloatArray(0))

    private fun widened(samples: FloatArray): FloatArray = samples.takeIf { isNarrowing } ?: mix.process(samples)
}
