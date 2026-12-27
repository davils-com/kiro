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

package com.davils.kiro.platform.audio.decode.internal.system.measure

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.unsigned

private const val PACKED_SECONDS: Double = 0.04

internal fun measureOf(bytes: ByteArray, codec: AudioCodec?): Measure = AdtsFrames.measure(bytes)
    ?: OggPackets.takeIf { codec == AudioCodec.Opus }?.measure(bytes)
    ?: MatroskaBlocks(bytes).measure()
    ?: Mp4Samples(bytes).measure(codec)
    ?: Measure(seconds = bytes.size * PACKED_SECONDS, channels = Measure.MOST_CHANNELS)

internal fun ByteArray.names(at: Int, name: String): Boolean {
    val isStarting = at + name.length <= size && unsigned(at) == name.first().code
    return isStarting && latin(index = at, size = name.length) == name
}
