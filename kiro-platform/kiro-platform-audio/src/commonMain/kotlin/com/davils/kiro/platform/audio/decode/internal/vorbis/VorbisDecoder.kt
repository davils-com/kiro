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

package com.davils.kiro.platform.audio.decode.internal.vorbis

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.decode.internal.ogg.OggPacket
import com.davils.kiro.platform.audio.decode.internal.ogg.OggStream
import com.davils.kiro.platform.audio.tag.internal.VorbisTexts

internal class VorbisDecoder private constructor(
    override val info: AudioInfo,
    private val packets: VorbisPackets,
    private val packet: VorbisPacket,
    private val begin: Long,
    private val longSize: Int,
) : RawDecoder {
    private val origin = begin.coerceAtLeast(0L)
    private var place = begin

    override suspend fun next(): FloatArray? {
        var samples: FloatArray? = null
        var isOver = false
        while (samples == null && !isOver) {
            val found = packets.next()
            isOver = found == null
            samples = found?.let(::decoded)
        }
        return samples
    }

    private fun decoded(found: OggPacket): FloatArray? {
        val samples = packet.decode(found.bytes) ?: return null
        val channels = info.format.channels
        val count = (samples.size / channels).toLong()
        val last = found.place?.takeIf { found.isLast }?.minus(place) ?: count
        val from = (-place).coerceIn(minimumValue = 0L, maximumValue = count)
        val to = last.coerceIn(minimumValue = from, maximumValue = count)
        place += count
        return samples.copyOfRange(fromIndex = from.toInt() * channels, toIndex = to.toInt() * channels)
    }

    override suspend fun seek(frame: Long): Long {
        val target = minOf(a = frame, b = Long.MAX_VALUE - origin) + origin
        moveBefore(target - longSize)
        if (place > target) moveBefore(0L)
        return maxOf(a = place, b = origin) - origin
    }

    private suspend fun moveBefore(goal: Long) {
        packet.reset()
        place = packets.moveBefore(goal) ?: begin
    }

    companion object {
        suspend fun open(feed: ByteFeed, stream: OggStream, head: ByteArray, chain: Allowance): VorbisDecoder {
            val shape = VorbisShape(head)
            val texts = stream.require().bytes
            ensure(VorbisSetup.isHead(packet = texts, kind = VorbisSetup.TEXTS))
            val setup =
                VorbisSetup(packet = stream.require().bytes, channels = shape.format.channels, chain = chain)
            val packet = VorbisPacket(shape = shape, setup = setup)
            val first = feed.position
            val packets = VorbisPackets(stream = stream, first = first, sizeOf = packet::sizeOf)
            val begin = packets.begin()
            val frames = stream.lastPlace(first)?.minus(begin.coerceAtLeast(0L))
            val most = feed.size ?: 0L
            val info = AudioInfo(
                container = AudioContainer.Ogg,
                codec = AudioCodec.Vorbis,
                format = shape.format,
                frames = frames?.takeIf { count -> count > 0L && count / (shape.longSize / 2) <= most },
                tags = VorbisTexts.of(bytes = texts, start = VorbisSetup.HEAD),
            )
            return VorbisDecoder(
                info = info,
                packets = packets,
                packet = packet,
                begin = begin,
                longSize = shape.longSize,
            )
        }
    }
}
