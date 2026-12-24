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

package com.davils.kiro.platform.audio.decode.internal.pcm

import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.pcm.internal.PcmCoding

internal class PcmDecoder(
    override val info: AudioInfo,
    private val feed: ByteFeed,
    private val coding: PcmCoding,
    private val isBig: Boolean,
    private val section: Section,
) : RawDecoder {
    private val frameSize = coding.size * info.format.channels

    init {
        feed.moveTo(section.start)
    }

    override suspend fun next(): FloatArray? {
        val left = (section.end - feed.position).coerceAtMost(PIECE.toLong() * frameSize).toInt()
        val _ = feed.fill(left)
        val frames = minOf(a = left, b = feed.available) / frameSize
        return coding.decode(bytes = feed.take(frames * frameSize), isBig = isBig).takeIf { frames > 0 }
    }

    override suspend fun seek(frame: Long): Long {
        val target = frame.coerceAtMost(section.size / frameSize)
        feed.moveTo(section.start + target * frameSize)
        return target
    }

    private companion object {
        const val PIECE: Int = 4_096
    }
}
