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

import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.decode.internal.flac.FlacBlocks
import com.davils.kiro.platform.audio.decode.internal.flac.FlacDecoder
import com.davils.kiro.platform.audio.decode.internal.flac.FlacFrame
import com.davils.kiro.platform.audio.decode.internal.flac.FlacHead
import com.davils.kiro.platform.audio.decode.internal.flac.FlacShape
import com.davils.kiro.platform.audio.decode.internal.unsigned

internal class OggFlacDecoder private constructor(
    override val info: AudioInfo,
    private val stream: OggStream,
    private val first: Long,
    private val shape: FlacShape,
    private var waiting: OggPacket?,
) : RawDecoder {
    private val frame = FlacFrame(shape)

    override suspend fun next(): FloatArray? {
        val packet = waiting ?: stream.next()
        waiting = null
        return packet?.let { found -> frame.decode(bytes = found.bytes, start = 0, end = found.bytes.size) }
    }

    override suspend fun seek(frame: Long): Long {
        val _ = stream.moveBefore(place = frame, first = first)
        waiting = stream.next()
        val bytes = waiting?.bytes ?: return frame
        return FlacHead.of(bytes = bytes, start = 0, end = bytes.size, shape = shape)?.sample ?: 0L
    }

    companion object {
        private const val HEAD: Int = 13
        private const val FRAME: Int = 0xFF

        suspend fun open(feed: ByteFeed, stream: OggStream, head: ByteArray): OggFlacDecoder {
            val blocks = FlacBlocks()
            if (head.size < HEAD) throw AudioException(AudioFailureReason.Damaged, feed.position)
            var block = head.copyOfRange(fromIndex = HEAD, toIndex = head.size)
            var first = feed.position
            var packet: OggPacket? = null
            add(blocks = blocks, block = block, position = 0L)
            while (!isLast(block)) {
                first = feed.position
                packet = stream.require()
                block = packet.bytes
                add(blocks = blocks, block = block, position = first)
            }
            val sound = packet.takeIf { isFrame(block) }
            if (sound == null) first = feed.position
            val shape = blocks.shape ?: throw AudioException(AudioFailureReason.Damaged, feed.position)
            val whole = FlacDecoder.infoOf(blocks = blocks, container = AudioContainer.Ogg, shape = shape)
            val info = whole.takeUnless { stream.isChained(first) } ?: whole.copy(frames = null, length = null)
            return OggFlacDecoder(info = info, stream = stream, first = first, shape = shape, waiting = sound)
        }

        private fun isFrame(block: ByteArray): Boolean = block.isNotEmpty() && block.unsigned(0) == FRAME

        private fun isLast(block: ByteArray): Boolean = block.isNotEmpty() && block.unsigned(0) >= FlacBlocks.LAST

        private fun add(blocks: FlacBlocks, block: ByteArray, position: Long) {
            if (block.size < FlacBlocks.HEAD) return
            val content = block.copyOfRange(fromIndex = FlacBlocks.HEAD, toIndex = block.size)
            blocks.add(kind = block.unsigned(0) and FlacBlocks.KIND, bytes = content, position = position)
        }
    }
}
