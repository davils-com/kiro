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

package com.davils.kiro.platform.audio.decode.internal.mpeg

internal class MpegChannel {
    val lines: IntArray = IntArray(MpegHead.GRANULE)
    val spectrum: FloatArray = FloatArray(MpegHead.GRANULE)
    val factors: List<ScaleFactors> = List(2) { ScaleFactors() }
    private val ordered = FloatArray(MpegHead.GRANULE)
    private val bands = FloatArray(MpegHead.GRANULE)
    private val hybrid = Hybrid()
    private val synthesis = Synthesis()

    fun play(granule: Granule, slots: List<Slot>, into: FloatArray, offset: Int, step: Int) {
        slots.forEach { slot ->
            for (index in 0..<slot.size) ordered[slot.target + index * slot.step] = spectrum[slot.start + index]
        }
        hybrid.apply(spectrum = ordered, granule = granule, into = bands)
        for (time in 0..<Hybrid.LINES) {
            val at = offset + time * Hybrid.BANDS * step
            synthesis.apply(bands = bands, time = time, into = into, offset = at, step = step)
        }
    }
}
