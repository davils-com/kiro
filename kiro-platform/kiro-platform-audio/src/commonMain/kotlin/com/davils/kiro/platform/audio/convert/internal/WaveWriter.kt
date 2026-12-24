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

package com.davils.kiro.platform.audio.convert.internal

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.convert.AudioConversion
import com.davils.kiro.platform.audio.convert.MediaSink
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.tag.AudioTags
import com.davils.kiro.platform.audio.tag.internal.WaveTexts
import com.davils.kore.core.failure.attempted

internal class WaveWriter(
    private val target: MediaSink,
    private val format: AudioFormat,
    private val conversion: AudioConversion,
) {
    private val depth = conversion.depth
    private val head = WaveHead(format = format, depth = depth)
    private var isStarted = false
    private var dataSize = 0L

    suspend fun write(samples: FloatArray) {
        if (samples.isEmpty()) return
        val size = samples.size.toLong() * depth.bits / Byte.SIZE_BITS
        if (size > conversion.limit - dataSize) throw AudioException(AudioFailureReason.TooLarge)
        start()
        val bytes = SampleBytes.of(samples = samples, depth = depth)
        put(at = WaveHead.SIZE + dataSize, bytes = bytes)
        dataSize += bytes.size
    }

    suspend fun finish(tags: AudioTags): AudioInfo {
        start()
        val padding = ByteArray((dataSize % 2).toInt())
        val texts = WaveTexts.bytesOf(tags)
        val tail = padding + texts
        if (tail.isNotEmpty()) put(at = WaveHead.SIZE + dataSize, bytes = tail)
        put(at = 0L, bytes = head.of(fileSize = WaveHead.SIZE + dataSize + tail.size, dataSize = dataSize))
        return AudioInfo(
            container = AudioContainer.Wav,
            codec = AudioCodec.Pcm,
            format = format,
            frames = dataSize / head.frameSize,
            bitDepth = depth.bits,
            tags = AudioTags(texts = WaveTexts.keptOf(tags)),
        )
    }

    private suspend fun start() {
        if (isStarted) return
        isStarted = true
        put(at = 0L, bytes = head.of(fileSize = WaveHead.SIZE, dataSize = 0L))
    }

    private suspend fun put(at: Long, bytes: ByteArray) {
        attempted { target.write(at = at, from = bytes) }
            .onFailure { throw AudioException(AudioFailureReason.Unwritable, at) }
    }
}
