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

package com.davils.kiro.platform.audio.decode.internal.flac

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kore.core.failure.isolated

internal class FlacDecoder private constructor(
    override val info: AudioInfo,
    private val feed: ByteFeed,
    private val shape: FlacShape,
) : RawDecoder {
    private val frame = FlacFrame(shape)
    private val probe = FlacFrame(shape)
    private val first = feed.position

    override suspend fun next(): FloatArray? {
        val _ = feed.fill(shape.largestFrame)
        if (feed.available < SMALLEST) return null
        val start = feed.offset
        val samples = frame.decode(bytes = feed.array, start = start, end = start + feed.available)
        feed.skip(frame.size)
        return samples
    }

    override suspend fun seek(frame: Long): Long {
        var low = first
        var high = feed.size ?: first
        var best = 0L
        while (high - low > shape.largestFrame) {
            val middle = low + (high - low) / 2
            val found = headFrom(middle)
            if (found != null && found.sample <= frame) {
                low = feed.position
                best = found.sample
            }
            if (found == null || found.sample > frame) high = middle
        }
        feed.moveTo(low)
        return walked(frame = frame, from = best)
    }

    private suspend fun walked(frame: Long, from: Long): Long {
        var place = feed.position
        var sample = from
        var isBefore = true
        while (isBefore) {
            feed.moveTo(place + 1)
            val next = headFrom(place + 1)
            isBefore = next != null && next.sample in sample + 1..frame
            if (isBefore) {
                place = feed.position
                sample = next?.sample ?: sample
            }
        }
        feed.moveTo(place)
        return sample
    }

    private suspend fun headFrom(position: Long): FlacHead? {
        feed.moveTo(position)
        var searched = 0
        while (searched <= shape.largestFrame * 2 && (feed.fill(FlacHead.LARGEST) || feed.available >= SMALLEST)) {
            val head = feed.takeIf { bytes -> bytes[0] == SYNC }?.let { head() }
            if (head != null && isWhole()) return head
            feed.skip(1)
            searched++
        }
        return null
    }

    private fun head(): FlacHead? {
        val end = feed.offset + feed.available
        return FlacHead.of(bytes = feed.array, start = feed.offset, end = end, shape = shape)
    }

    private suspend fun isWhole(): Boolean {
        val _ = feed.fill(shape.largestFrame)
        val start = feed.offset
        val tried = isolated { probe.decode(bytes = feed.array, start = start, end = start + feed.available) }
        return tried.getOrNull() != null
    }

    companion object {
        private const val SMALLEST: Int = 9
        private const val MARK: Int = 4
        private const val SYNC: Int = 0xFF

        suspend fun open(feed: ByteFeed): FlacDecoder {
            feed.skip(MARK)
            val blocks = FlacBlocks()
            blocks.read(feed)
            val shape = blocks.shape ?: throw AudioException(AudioFailureReason.Damaged, feed.position)
            return FlacDecoder(info = infoOf(blocks, AudioContainer.Flac, shape), feed = feed, shape = shape)
        }

        fun infoOf(blocks: FlacBlocks, container: AudioContainer, shape: FlacShape): AudioInfo = AudioInfo(
            container = container,
            codec = AudioCodec.Flac,
            format = shape.format,
            frames = shape.frames,
            bitDepth = shape.bits,
            tags = blocks.texts.build(),
        )
    }
}
