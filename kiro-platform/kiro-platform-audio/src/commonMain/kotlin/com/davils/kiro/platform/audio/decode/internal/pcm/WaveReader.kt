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

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.tag.AudioTags
import com.davils.kiro.platform.audio.tag.internal.Id3Reader
import com.davils.kiro.platform.audio.tag.internal.WaveTexts

internal class WaveReader(private val feed: ByteFeed) {
    private var shape: WaveShape? = null
    private var data: Section? = null
    private var longSize: Long? = null
    private var promised = 0L
    private var tags: AudioTags = AudioTags.None

    suspend fun open(): PcmDecoder {
        promised = CHUNK_HEAD + feed.take(HEAD).little(index = NAME, size = NAME)
        var count = 0
        while (count < Limits.CHUNKS && feed.fill(CHUNK_HEAD)) {
            val chunk = chunk()
            read(chunk)
            if (isComplete(chunk)) break
            feed.moveTo(chunk.end + chunk.size % 2)
            count++
        }
        return decoder()
    }

    private suspend fun chunk(): Section {
        val head = feed.take(CHUNK_HEAD)
        val name = head.latin(index = 0, size = NAME)
        val size = head.little(index = NAME, size = NAME)
        val long = longSize.takeIf { name == DATA && size == UNKNOWN_SIZE }
        return Section(name = name, start = feed.position, size = long ?: size)
    }

    private fun isComplete(chunk: Section): Boolean {
        val size = feed.size ?: return data != null
        return chunk.end >= size
    }

    private suspend fun read(chunk: Section) {
        when (chunk.name) {
            "fmt " -> shape = WaveShape.of(bytes = small(chunk), position = chunk.start)
            "ds64" -> longSize = longSizeOf(bytes = small(chunk), position = chunk.start)
            DATA -> data = data ?: chunk
            "LIST" -> tags = WaveTexts.of(small(chunk)) ?: tags
            "id3 ", "ID3 " -> tags = Id3Reader.of(small(chunk)) ?: tags
        }
    }

    private fun longSizeOf(bytes: ByteArray, position: Long): Long? {
        if (bytes.size < LONG_END) return null
        val size = bytes.little(index = LONG_SIZE, size = LONG_SIZE)
        if (size !in 0L..LARGEST) throw AudioException(AudioFailureReason.Damaged, position)
        return size
    }

    private suspend fun small(chunk: Section): ByteArray {
        if (chunk.size > Limits.TAG) throw AudioException(AudioFailureReason.TooLarge, chunk.start)
        return feed.take(chunk.size.toInt())
    }

    private fun decoder(): PcmDecoder {
        val shape = shape ?: throw AudioException(AudioFailureReason.Damaged, feed.position)
        val data = data ?: throw AudioException(AudioFailureReason.Damaged, feed.position)
        val end = feed.size ?: Long.MAX_VALUE
        val isOpen = data.end > end || (data.size == 0L && !isDescribed(data))
        val size = (end - data.start).takeIf { isOpen } ?: data.size
        val frames = size / (shape.coding.size * shape.format.channels)
        val info = AudioInfo(
            container = AudioContainer.Wav,
            codec = AudioCodec.Pcm,
            format = shape.format,
            frames = frames.takeUnless { feed.size == null && isOpen },
            bitDepth = shape.coding.bits,
            tags = tags,
        )
        val section = Section(name = DATA, start = data.start, size = size)
        return PcmDecoder(info = info, feed = feed, coding = shape.coding, isBig = false, section = section)
    }

    private fun isDescribed(data: Section): Boolean = promised > data.end && promised <= (feed.size ?: UNKNOWN_SIZE)

    private companion object {
        const val HEAD: Int = 12
        const val CHUNK_HEAD: Int = 8
        const val NAME: Int = 4
        const val DATA: String = "data"
        const val LONG_SIZE: Int = 8
        const val LONG_END: Int = 16
        const val UNKNOWN_SIZE: Long = 0xFFFFFFFFL
        const val LARGEST: Long = Long.MAX_VALUE / 2
    }
}
