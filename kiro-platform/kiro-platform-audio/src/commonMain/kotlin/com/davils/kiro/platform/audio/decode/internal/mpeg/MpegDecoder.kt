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

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.Breath
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.tag.AudioTags
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class MpegDecoder private constructor(
    override val info: AudioInfo,
    override val lead: Long,
    private val feed: ByteFeed,
    private val stream: MpegStream,
    private val first: Long,
    private val frameSize: Int,
) : RawDecoder {
    private var frame = MpegFrame(info.format.channels)
    private val places = mutableListOf(first)
    private var index = 0L

    override suspend fun next(): FloatArray? {
        val head = stream.next()?.takeIf { found -> feed.fill(found.size) } ?: return null
        mark()
        index++
        return frame.decode(bytes = feed.take(head.size), head = head)
    }

    override suspend fun seek(frame: Long): Long {
        this.frame = MpegFrame(info.format.channels)
        val target = (frame / frameSize - WARM_UP).coerceAtLeast(0L)
        val known = (target / STRIDE).coerceAtMost(places.lastIndex.toLong())
        feed.moveTo(places[known.toInt()])
        index = known * STRIDE
        val breath = Breath()
        while (index < target) {
            breath.take()
            val head = stream.next() ?: break
            mark()
            feed.moveTo(feed.position + head.size)
            index++
        }
        return index * frameSize
    }

    private fun mark() {
        if (index == places.size.toLong() * STRIDE) places += feed.position
    }

    companion object {
        private const val WARM_UP: Long = 24L
        private const val STRIDE: Long = 64L
        private const val BYTE_RATE: Double = 125.0

        suspend fun open(feed: ByteFeed, tags: AudioTags): MpegDecoder {
            val stream = MpegStream(feed)
            val head = stream.next() ?: throw AudioException(AudioFailureReason.UnknownFormat, feed.position)
            feed.require(head.size)
            val frame = feed.array.copyOfRange(fromIndex = feed.offset, toIndex = feed.offset + head.size)
            val start = MpegStart.of(frame = frame, head = head)
            if (start != null) feed.skip(head.size)
            val lead = start?.lead ?: 0L
            val total = start?.frames?.let { count -> count * head.frames - lead - trimOf(start) }
            val frames = total?.takeIf { count -> count > 0L }
            return MpegDecoder(
                info = AudioInfo(
                    container = AudioContainer.Mpeg,
                    codec = AudioCodec.Mp3,
                    format = AudioFormat(sampleRate = head.sampleRate, channels = head.channels),
                    frames = frames,
                    length = lengthOf(frames = frames, feed = feed, head = head),
                    tags = tags,
                ),
                lead = lead,
                feed = feed,
                stream = stream,
                first = feed.position,
                frameSize = head.frames,
            )
        }

        private fun trimOf(start: MpegStart): Long = (start.padding - (start.lead - start.delay)).coerceAtLeast(0L)

        private suspend fun lengthOf(frames: Long?, feed: ByteFeed, head: MpegHead): Duration? {
            val exact = frames?.let { count -> (count.toDouble() / head.sampleRate).seconds }
            if (exact != null) return exact
            val rest = feed.size?.let { size -> size - feed.position - MpegTags.behind(feed) }
            return rest?.let { bytes -> (bytes / (head.bitRate * BYTE_RATE)).seconds }
        }
    }
}
