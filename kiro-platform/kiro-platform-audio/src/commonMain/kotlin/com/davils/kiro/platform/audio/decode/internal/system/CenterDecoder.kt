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

package com.davils.kiro.platform.audio.decode.internal.system

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import kotlin.math.sqrt

internal class CenterDecoder(private val raw: RawDecoder) : RawDecoder {
    override val info: AudioInfo =
        raw.info.copy(format = AudioFormat(sampleRate = raw.info.format.sampleRate, channels = TARGET))

    override val lead: Long get() = raw.lead

    override suspend fun next(): FloatArray? = raw.next()?.let(::placed)

    private fun placed(samples: FloatArray): FloatArray = FloatArray(samples.size / SOURCE * TARGET) { index ->
        val channel = index % TARGET
        val sample = samples[index / TARGET * SOURCE + minOf(a = channel, b = BACK)]
        sample.takeIf { channel < BACK } ?: (sample * SHARE)
    }

    override suspend fun seek(frame: Long): Long = raw.seek(frame)

    override fun close() {
        raw.close()
    }

    companion object {
        private const val SOURCE: Int = 4
        private const val TARGET: Int = 5
        private const val BACK: Int = 3
        private val SHARE: Float = sqrt(0.5f)

        fun of(raw: RawDecoder, sound: SystemSound): RawDecoder {
            val isPlaced = sound.isCentered && raw.info.format.channels == SOURCE
            return raw.takeUnless { isPlaced } ?: CenterDecoder(raw)
        }
    }
}
