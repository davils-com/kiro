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

package com.davils.kiro.platform.audio.play.internal

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioFormat
import kotlin.concurrent.Volatile

internal class Tape(val format: AudioFormat) {
    private val frames = format.sampleRate * SECONDS
    private val samples = FloatArray(frames * format.channels)

    @Volatile
    private var written = 0L

    fun write(sound: FloatArray) {
        val start = written * format.channels
        sound.forEachIndexed { index, sample -> samples[((start + index) % samples.size).toInt()] = sample }
        written += sound.size / format.channels
    }

    fun clear() {
        written = 0L
    }

    fun read(end: Long, count: Int): AudioBlock? {
        val last = minOf(a = end, b = written)
        val first = maxOf(a = last - count, b = written - frames, c = 0L)
        if (first >= last) return null
        val start = first * format.channels
        val size = (last - first).toInt() * format.channels
        val sound = FloatArray(size) { index -> samples[((start + index) % samples.size).toInt()] }
        return AudioBlock(format = format, samples = sound)
    }

    private companion object {
        const val SECONDS: Int = 2
    }
}
