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

package com.davils.kiro.platform.audio.decode.internal.ogg

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.decode.internal.vorbis.Allowance

internal class OggChain(
    private val feed: ByteFeed,
    private val first: RawDecoder,
    private val open: suspend (OggStream, ByteArray, Allowance) -> RawDecoder,
) : RawDecoder {
    private var link = first
    private var count = 1
    private var allowance = Allowance(Limits.CHAIN)

    override val info: AudioInfo get() = first.info

    override suspend fun next(): FloatArray? {
        var samples = link.next()
        while (samples == null) {
            link = following() ?: return null
            samples = link.next()
        }
        return samples
    }

    private suspend fun following(): RawDecoder? {
        val [stream, head] = OggStream.after(feed) ?: return null
        count++
        if (count > Limits.CHUNKS) throw AudioException(AudioFailureReason.TooLarge, feed.position)
        val found = open(stream, head, allowance)
        val isAlike = found.info.format == first.info.format
        if (!isAlike) throw AudioException(AudioFailureReason.Unsupported, feed.position)
        return found
    }

    override suspend fun seek(frame: Long): Long {
        link = first
        count = 1
        allowance = Allowance(Limits.CHAIN)
        return first.seek(frame)
    }
}
