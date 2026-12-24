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

package com.davils.kiro.platform.audio.output.internal

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.convert.SampleDepth
import com.davils.kiro.platform.audio.convert.internal.SampleBytes
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.delay
import javax.sound.sampled.SourceDataLine
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class JavaSoundLine(override val format: AudioFormat, private val line: SourceDataLine) : AudioLine {
    @Volatile
    private var base = 0L

    init {
        val frameSize = format.channels * Short.SIZE_BYTES
        builtOn(line::close) {
            line.open(line.format, format.sampleRate / PARTS * frameSize)
            line.start()
        }
    }

    override val played: Long get() = (line.longFramePosition - base).coerceAtLeast(0L)

    override suspend fun write(samples: FloatArray) {
        val bytes = SampleBytes.of(samples = samples, depth = SampleDepth.Bits16)
        var written = 0
        while (written < bytes.size) {
            check(line.isOpen) { "The device was taken away" }
            val count = minOf(a = line.available(), b = bytes.size - written)
            if (count > 0) written += line.write(bytes, written, count)
            if (count == 0) delay(WAIT)
        }
    }

    override fun pause() {
        line.stop()
    }

    override fun resume() {
        line.start()
    }

    override fun flush() {
        line.flush()
        base = line.longFramePosition
    }

    override fun close() {
        line.close()
    }

    private companion object {
        const val PARTS: Int = 5
        val WAIT: Duration = 5.milliseconds
    }
}
